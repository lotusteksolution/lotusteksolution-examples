package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import com.example.bookshop.Book.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

/** The annotations are all there, but the constraints and the auditing config are not. */
@DataJpaTest(properties =
        "spring.sql.init.schema-locations=classpath:schema.sql,classpath:forgotten-constraints.sql")
class SilentTrapsTest {

    @Autowired AuthorRepository authors;
    @Autowired BookRepository books;
    @Autowired TestEntityManager em;
    @Test
    void createdDateStaysNullWithoutEnableJpaAuditing() {
        Author author = authors.saveAndFlush(new Author("Ann", "ann@example.com"));

        assertThat(author.getCreatedAt()).isNull();
    }

    @Test
    void columnUniqueDoesNotStopDuplicates() {
        authors.saveAndFlush(new Author("Ann", "same@example.com"));
        authors.saveAndFlush(new Author("Bob", "same@example.com"));

        assertThat(authors.count()).isEqualTo(2);
    }

    @Test
    void addingOnlyToTheOneToManyListSavesNoForeignKey() {
        Author author = new Author("Ann", "ann@example.com");
        author.getBooks().add(new Book("Lost Book", new BigDecimal("10.00"), Status.DRAFT));
        Long authorId = authors.saveAndFlush(author).getId();
        em.clear();

        assertThat(books.count()).isEqualTo(1);
        assertThat(authors.findById(authorId).orElseThrow().getBooks()).isEmpty();
    }
}
