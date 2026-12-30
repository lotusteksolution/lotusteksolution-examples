create table products (
  id integer generated always as identity primary key,
  name text not null unique,
  category text not null,
  price_cents integer not null
);

create table orders (
  id bigint generated always as identity (start with 1001) primary key,
  order_date date not null default current_date,
  customer text not null,
  product_id integer not null references products,
  amount_cents integer not null,
  status text not null check (status in ('paid', 'pending', 'refunded'))
);

create index orders_by_date on orders (order_date);
