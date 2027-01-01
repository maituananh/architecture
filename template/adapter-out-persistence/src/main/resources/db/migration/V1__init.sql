create table notes (
    id         uuid primary key,
    title      varchar(200) not null,
    body       text         not null,
    created_at timestamptz  not null
);
