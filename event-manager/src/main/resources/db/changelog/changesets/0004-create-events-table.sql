--liquibase formatted sql
--changeset linx7a:0004-create-events-table

create table events (
    id bigserial primary key,
    name varchar not null,
    owner_id bigint not null references user_account (id),
    max_places int not null check (max_places >= 1),
    occupied_places int not null check (occupied_places >= 0 and occupied_places <= max_places),
    start_at timestamp not null,
    cost int not null check (cost >= 1),
    duration_minutes int not null check (duration_minutes >= 30),
    location_id bigint not null references locations (id),
    status varchar not null
);