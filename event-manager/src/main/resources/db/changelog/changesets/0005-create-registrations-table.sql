--liquibase formatted sql
--changeset linx7a:0005-create-registrations-table
create table registrations (
    id bigserial primary key,
    event_id bigint not null references events (id),
    user_id bigint not null references user_account (id),
    created_at timestamp not null,
    unique (event_id, user_id)
);