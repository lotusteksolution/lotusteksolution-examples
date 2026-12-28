package com.example.demo.repository;

import com.example.demo.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findsUsersByPartOfTheirName() {
        entityManager.persist(new User(null, "Joanna"));
        entityManager.persist(new User(null, "Anna"));
        entityManager.persist(new User(null, "Bob"));

        assertThat(userRepository.findByNameContainingIgnoreCaseOrderByName("ANN"))
                .extracting(User::getName)
                .containsExactly("Anna", "Joanna");
    }

    @Test
    void findByIdAfterSaveOnlyReturnsTheCachedObject() {
        User saved = userRepository.save(new User(null, "Bob"));

        User found = userRepository.findById(saved.getId()).orElseThrow();

        assertThat(found).isSameAs(saved); // same Java object, no SELECT was sent
    }

    @Test
    void savesAndReallyReadsBackFromTheDatabase() {
        User saved = userRepository.save(new User(null, "Bob"));
        entityManager.flush(); // send pending SQL
        entityManager.clear(); // forget the cached objects

        User found = userRepository.findById(saved.getId()).orElseThrow();

        assertThat(found).isNotSameAs(saved);
        assertThat(found.getName()).isEqualTo("Bob");
    }
}
