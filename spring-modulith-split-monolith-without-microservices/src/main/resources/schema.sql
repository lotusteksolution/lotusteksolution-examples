create table if not exists stock (
  sku       varchar(40) primary key,
  available int not null
);

create table if not exists orders (
  id       uuid primary key,
  sku      varchar(40) not null,
  quantity int not null,
  email    varchar(200) not null
);

merge into stock (sku, available) key (sku) values ('KEYBOARD', 1000);
