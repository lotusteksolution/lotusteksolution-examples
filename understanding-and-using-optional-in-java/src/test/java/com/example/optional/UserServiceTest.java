package com.example.optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private final UserRepository active = new UserRepository();
    private final UserRepository archive = new UserRepository();
    private final UserService service = new UserService(active, archive);

    @BeforeEach
    void addAlice() {
        active.insert("alice@example.com", "Alice");
    }

    @Test
    void orElseInsertsADuplicateEvenWhenTheUserExists() {
        User found = service.getOrCreateBroken("alice@example.com");

        assertEquals(1, found.id());        // the right user comes back...
        assertEquals(2, active.count());    // ...but a second Alice was saved
    }

    @Test
    void orElseGetInsertsOnlyWhenTheUserIsMissing() {
        service.getOrCreate("alice@example.com");
        assertEquals(1, active.count());

        service.getOrCreate("bob@example.com");
        assertEquals(2, active.count());
    }

    @Test
    void mapToNullMakesAnExistingUserLookMissing() {
        active.insert("carol@example.com", null);

        assertThrows(UserNotFoundException.class,
                () -> service.nicknameBroken("carol@example.com"));
        assertEquals(Optional.empty(), service.nickname("carol@example.com"));
        assertThrows(UserNotFoundException.class,
                () -> service.nickname("nobody@example.com"));
    }

    @Test
    void displayNameFallsBackToGuest() {
        active.insert("carol@example.com", null);
        active.insert("dave@example.com", "  ");

        assertEquals("Alice", service.displayName("alice@example.com"));
        assertEquals("Guest", service.displayName("carol@example.com"));
        assertEquals("Guest", service.displayName("dave@example.com"));
        assertEquals("Guest", service.displayName("nobody@example.com"));
    }

    @Test
    void orChecksTheArchiveOnlyAsAFallback() {
        archive.insert("old@example.com", "Old");

        assertEquals("Old", service.findAnywhere("old@example.com").orElseThrow().nickname());
        assertTrue(service.findAnywhere("nobody@example.com").isEmpty());
    }

    @Test
    void streamDropsTheMissingUsers() {
        List<User> users = service.findAll(List.of("alice@example.com", "nobody@example.com"));

        assertEquals(List.of(new User(1, "alice@example.com", "Alice")), users);
    }

    @Test
    void errorsSayWhatIsMissing() {
        var vague = assertThrows(NoSuchElementException.class,
                () -> active.findByEmail("nobody@example.com").get());
        assertEquals("No value present", vague.getMessage());

        var clear = assertThrows(UserNotFoundException.class,
                () -> service.getRequired("nobody@example.com"));
        assertEquals("No user with email nobody@example.com", clear.getMessage());
    }
}
