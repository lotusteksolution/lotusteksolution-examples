-- The default fills the rows that already exist, then new rows must say it themselves
alter table books add column language varchar(2) not null default 'en';
alter table books alter column language drop default;
