package com.example.optional;

public class Main {

    public static void main(String[] args) {
        UserRepository active = new UserRepository();
        UserService service = new UserService(active, new UserRepository());
        active.insert("alice@example.com", "Alice");

        service.getOrCreate("alice@example.com");
        System.out.println("After orElseGet: " + active.count() + " row");

        service.getOrCreateBroken("alice@example.com");
        System.out.println("After orElse:    " + active.count() + " rows");

        active.findByEmail("bob@example.com").ifPresentOrElse(
                user -> System.out.println("Found " + user.email()),
                () -> System.out.println("Bob not found"));
    }
}
