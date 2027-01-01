package com.example.notify;

import java.util.Locale;

public enum Channel {
    EMAIL, SMS, PUSH;

    public static Channel from(String value) {
        try {
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new UnknownChannelException(value);
        }
    }
}
