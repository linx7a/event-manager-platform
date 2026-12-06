--liquibase formatted sql
--changeset linx7a:0003-create-users-table
create table user_account (
    id bigserial primary key,
    login varchar not null unique,
    password_hash varchar not null,
    age int not null check (age > 0),
    role varchar not null
);