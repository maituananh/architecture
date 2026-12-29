-- Điểm thưởng (case D28): context Loyalty, schema riêng, không khoá ngoại sang ordering.
create schema loyalty;

create table loyalty.accounts (
    customer_email varchar(254) primary key
);

create table loyalty.points (
    customer_email varchar(254) not null references loyalty.accounts (customer_email),
    order_number   varchar(20)  not null,
    points         bigint       not null check (points >= 0),
    primary key (customer_email, order_number)
);
