package com.example.logs;

public abstract class LogSource {

    private final String label;

    protected LogSource() {
        this.label = describe(); // runs the subclass's method
    }

    protected abstract String describe();

    public String label() {
        return label;
    }
}
