create table if not exists orders (
    id             uuid primary key,
    customer_email text not null,
    total          numeric(12, 2) not null,
    status         text not null,
    created_at     timestamptz not null default now()
);

create table if not exists outbox (
    id           bigint generated always as identity primary key,
    topic        text not null,
    message_key  text not null,
    payload      text not null,
    created_at   timestamptz not null default now(),
    published_at timestamptz
);

-- stays small: only contains rows that still need sending
create index if not exists outbox_pending on outbox (id) where published_at is null;

create table if not exists processed_event (
    event_id uuid primary key
);

create table if not exists email_job (
    id        bigint generated always as identity primary key,
    order_id  uuid not null,
    recipient text not null,
    sent_at   timestamptz
);
