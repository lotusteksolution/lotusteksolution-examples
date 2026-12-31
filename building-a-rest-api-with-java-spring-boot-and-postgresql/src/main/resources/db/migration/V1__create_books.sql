create table books (
    id     bigint generated always as identity primary key,
    title  varchar(200) not null,
    author varchar(200) not null,
    isbn   varchar(13)  not null,
    constraint uk_books_isbn unique (isbn)
);
