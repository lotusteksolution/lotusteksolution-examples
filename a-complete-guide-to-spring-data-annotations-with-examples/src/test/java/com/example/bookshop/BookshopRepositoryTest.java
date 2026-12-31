package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.bookshop.Book.Status;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(JpaAuditingConfig.class)
class BookshopRepositoryTest {

    @Autowired AuthorRepository authors;
    @Autowired BookRepository books;
    @Autowired TestEntityManager em;
    @Autowired EntityManagerFactory emf;

    @Test
    void auditingFillsTheDates() {
        Author author = authors.saveAndFlush(new Author("Ann", "ann@example.com"));

        assertThat(author.getCreatedAt()).isNotNull();
        assertThat(author.getUpdatedAt()).isNotNull();
    }

    @Test
    void databaseConstraintStopsDuplicates() {
        authors.saveAndFlush(new Author("Ann", "same@example.com"));

        assertThatThrownBy(() -> authors.saveAndFlush(new Author("Bob", "same@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void notNullForeignKeyMakesTheForgottenSideFail() {
        Author author = new Author("Ann", "ann@example.com");
        author.getBooks().add(new Book("Lost Book", new BigDecimal("10.00"), Status.DRAFT));

        assertThatThrownBy(() -> authors.saveAndFlush(author))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void addBookSavesTheForeignKey() {
        Long authorId = saveAuthorWithBook("ann@example.com", "Kept Book", "10.00").getId();
        em.clear();

        assertThat(authors.findById(authorId).orElseThrow().getBooks())
                .extracting(Book::getTitle).containsExactly("Kept Book");
    }

    @Test
    void bulkUpdateSkipsLastModifiedDateAndVersion() {
        Author author = saveAuthorWithBook("ann@example.com", "Some Book", "10.00");
        Long bookId = author.getBooks().get(0).getId();
        em.clear();
        Book before = books.findById(bookId).orElseThrow();

        books.changeStatusUnaudited(author.getId(), Status.RETIRED);

        Book after = books.findById(bookId).orElseThrow();
        assertThat(after.getStatus()).isEqualTo(Status.RETIRED);
        assertThat(after.getUpdatedAt()).isEqualTo(before.getUpdatedAt());
        assertThat(after.getVersion()).isEqualTo(before.getVersion());
    }

    @Test
    void bulkUpdateCanSetThemItself() {
        Author author = saveAuthorWithBook("ann@example.com", "Some Book", "10.00");
        Long bookId = author.getBooks().get(0).getId();
        Instant now = Instant.parse("2030-01-01T00:00:00Z");

        books.changeStatus(author.getId(), Status.RETIRED, now);

        Book after = books.findById(bookId).orElseThrow();
        assertThat(after.getUpdatedAt()).isEqualTo(now);
        assertThat(after.getVersion()).isEqualTo(1);
    }

    @Test
    void queriesWorkWithoutParam() {
        saveAuthorWithBook("ann@example.com", "Cheap Java", "10.00");
        saveAuthorWithBook("bob@example.com", "Pricey Java", "90.00");

        assertThat(books.findCheaperThan(new BigDecimal("50")))
                .extracting(Book::getTitle).containsExactly("Cheap Java");
        assertThat(books.findByTitleContainingIgnoreCase("java")).hasSize(2);
        assertThat(books.countRowsByStatus("ON_SALE")).isEqualTo(2);
    }

    @Test
    void entityGraphTurnsFourQueriesIntoOne() {
        saveAuthorWithBook("ann@example.com", "Book 1", "10.00");
        saveAuthorWithBook("bob@example.com", "Book 2", "10.00");
        saveAuthorWithBook("cat@example.com", "Book 3", "10.00");
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();

        em.clear();
        stats.clear();
        books.findAll().forEach(book -> book.getAuthor().getName());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(4);

        em.clear();
        stats.clear();
        books.findByStatus(Status.ON_SALE).forEach(book -> book.getAuthor().getName());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    private Author saveAuthorWithBook(String email, String title, String price) {
        Author author = new Author("Writer", email);
        author.addBook(new Book(title, new BigDecimal(price), Status.ON_SALE));
        return authors.saveAndFlush(author);
    }
}
