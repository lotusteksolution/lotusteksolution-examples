package com.example.bookapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 200)
    private String author;

    @Column(nullable = false, length = 13)
    private String isbn;

    @Column(nullable = false, length = 2)
    private String language;

    protected Book() {
        // for JPA
    }

    public Book(String title, String author, String isbn, String language) {
        change(title, author, isbn, language);
    }

    public final void change(String title, String author, String isbn, String language) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.language = language;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getLanguage() {
        return language;
    }
}
