package com.example.logs;

import module java.base;

public final class MessageCipher {

    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecureRandom random = new SecureRandom();
    private final SecretKey key;

    public MessageCipher(byte[] masterSecret, byte[] salt) {
        try {
            KDF hkdf = KDF.getInstance("HKDF-SHA256");
            AlgorithmParameterSpec spec = HKDFParameterSpec.ofExtract()
                    .addIKM(masterSecret)
                    .addSalt(salt)
                    .thenExpand("log-messages-v1".getBytes(StandardCharsets.UTF_8), 32);
            this.key = hkdf.deriveKey("AES", spec);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot derive the log key", e);
        }
    }

    public String encrypt(String text) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            byte[] ivAndText = ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv).put(encrypted).array();
            return Base64.getEncoder().encodeToString(ivAndText);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot encrypt the message", e);
        }
    }

    public String decrypt(String encoded) {
        try {
            byte[] ivAndText = Base64.getDecoder().decode(encoded);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, ivAndText, 0, IV_BYTES));
            byte[] text = cipher.doFinal(ivAndText, IV_BYTES, ivAndText.length - IV_BYTES);
            return new String(text, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot decrypt the message", e);
        }
    }
}
