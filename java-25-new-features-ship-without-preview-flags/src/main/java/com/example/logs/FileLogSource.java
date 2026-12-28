package com.example.logs;

public final class FileLogSource extends LogSource {

    private final String fileName;

    public FileLogSource(String fileName) {
        if (!fileName.endsWith(".log")) {
            throw new IllegalArgumentException("Not a log file: " + fileName);
        }
        this.fileName = fileName;
        super();
    }

    @Override
    protected String describe() {
        return "file:" + fileName;
    }
}
