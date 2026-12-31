package com.lotusteksolution.restmethods;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Set<String> PATCHABLE = Set.of("name", "email", "phone");

    private final UserStore users;
    private final Validator validator;

    public UserController(UserStore users, Validator validator) {
        this.users = users;
        this.validator = validator;
    }

    @GetMapping
    public List<User> list() {
        return users.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable long id) {
        return users.findById(id)
                .map(user -> ResponseEntity.ok().eTag(UserStore.etag(user)).body(user))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<User> create(
            @RequestHeader(name = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody UserRequest request) {
        User user = key == null ? users.create(request) : users.createOnce(key, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .build(user.id());
        return ResponseEntity.created(location).eTag(UserStore.etag(user)).body(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> replace(
            @PathVariable long id,
            @RequestHeader(name = "If-Match", required = false) String ifMatch,
            @Valid @RequestBody UserRequest request) {
        User user = users.update(id, ifMatch, current -> current.replaceWith(request));
        return ResponseEntity.ok().eTag(UserStore.etag(user)).body(user);
    }

    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public ResponseEntity<User> patch(
            @PathVariable long id,
            @RequestHeader(name = "If-Match", required = false) String ifMatch,
            @RequestBody Map<String, String> changes) {
        if (!PATCHABLE.containsAll(changes.keySet())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can only patch " + PATCHABLE);
        }
        User user = users.update(id, ifMatch, current -> current.replaceWith(merge(current, changes)));
        return ResponseEntity.ok().eTag(UserStore.etag(user)).body(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return users.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @RequestMapping(path = "/search", method = RequestMethod.QUERY)
    public List<User> search(@Valid @RequestBody UserSearch search) {
        return users.findAll().stream()
                .filter(user -> user.email().endsWith("@" + search.emailDomain()))
                .toList();
    }

    private UserRequest merge(User current, Map<String, String> changes) {
        // getOrDefault keeps the old value only when the field is missing. An explicit null stays null.
        UserRequest merged = new UserRequest(
                changes.getOrDefault("name", current.name()),
                changes.getOrDefault("email", current.email()),
                changes.getOrDefault("phone", current.phone()));
        if (!validator.validate(merged).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The patched user would be invalid");
        }
        return merged;
    }
}
