-- Simulates a migration where nobody copied the rules from the annotations.
alter table authors drop constraint uk_authors_email;
alter table authors alter column created_at drop not null;
alter table authors alter column updated_at drop not null;
alter table books alter column created_at drop not null;
alter table books alter column updated_at drop not null;
alter table books alter column author_id drop not null;
