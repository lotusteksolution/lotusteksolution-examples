create table if not exists order_step (
    order_id varchar(64) not null,
    sequence int         not null,
    type     varchar(20) not null,
    primary key (order_id, sequence)
);
