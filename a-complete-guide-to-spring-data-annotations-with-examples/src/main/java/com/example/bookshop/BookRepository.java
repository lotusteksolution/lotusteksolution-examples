package com.example.bookshop;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.bookshop.Book.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // No annotation: Spring Data builds the query from the method name
    List<Book> findByTitleContainingIgnoreCase(String text);

    // Loads the author in the same SELECT
    @EntityGraph(attributePaths = "author")
    List<Book> findByStatus(Status status);

    // JPQL: entity and field names, not table and column names
    @Query("select b from Book b where b.price < :max order by b.price")
    List<Book> findCheaperThan(BigDecimal max);

    // Plain SQL: table and column names
    @NativeQuery("select count(*) from books where status = :status")
    long countRowsByStatus(String status);

    // Trap: skips @LastModifiedDate and @Version
    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Book b set b.status = :status where b.author.id = :authorId")
    int changeStatusUnaudited(Long authorId, Status status);

    // Fix: write the audit and version columns yourself
    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Book b
            set b.status = :status, b.updatedAt = :now, b.version = b.version + 1
            where b.author.id = :authorId
            """)
    int changeStatus(Long authorId, Status status, Instant now);
}
