package com.lotusteksolution.restmethods;

public record User(long id, String name, String email, String phone, long version) {

    User replaceWith(UserRequest request) {
        return new User(id, request.name(), request.email(), request.phone(), version + 1);
    }
}
