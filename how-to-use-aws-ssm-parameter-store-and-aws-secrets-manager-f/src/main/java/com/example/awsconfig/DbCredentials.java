package com.example.awsconfig;

public record DbCredentials(String username, String password) {

    // The generated toString() would print the password into your logs
    @Override
    public String toString() {
        return "DbCredentials[username=" + username + ", password=***]";
    }
}
