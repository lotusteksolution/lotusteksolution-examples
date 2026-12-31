package com.lotusteksolution.restmethods;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.UnaryOperator;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class UserStore {

    private record FirstCall(UserRequest request, User created) {
    }

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<String, FirstCall> firstCalls = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public List<User> findAll() {
        return users.values().stream()
                .sorted(Comparator.comparingLong(User::id))
                .toList();
    }

    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    public User create(UserRequest request) {
        long id = ids.incrementAndGet();
        User user = new User(id, request.name(), request.email(), request.phone(), 1);
        users.put(id, user);
        return user;
    }

    public User createOnce(String key, UserRequest request) {
        // Atomic: a second call with the same key waits here, then gets the first result.
        FirstCall first = firstCalls.computeIfAbsent(key, k -> new FirstCall(request, create(request)));
        if (!first.request().equals(request)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "This Idempotency-Key was already used with a different body");
        }
        return first.created();
    }

    public User update(long id, String ifMatch, UnaryOperator<User> change) {
        // Atomic: the version check and the write cannot be split by another request.
        User updated = users.computeIfPresent(id, (key, current) -> {
            if (ifMatch != null && !ifMatch.equals(etag(current))) {
                throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
                        "The user changed since you read it. GET it again.");
            }
            return change.apply(current);
        });
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user with id " + id);
        }
        return updated;
    }

    public boolean delete(long id) {
        return users.remove(id) != null;
    }

    public static String etag(User user) {
        return "\"" + user.version() + "\"";
    }
}
