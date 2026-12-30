create table users (
  username text primary key,
  password text not null,
  enabled boolean not null
);

create table authorities (
  username text not null references users,
  authority text not null,
  primary key (username, authority)
);
