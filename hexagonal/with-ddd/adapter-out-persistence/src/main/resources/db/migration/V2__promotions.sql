-- Khuyến mãi (case D17). total là số tiền khách trả, tức là tiền hàng trừ discount.
alter table ordering.orders
    add column promotion_code varchar(20),
    add column discount       bigint not null default 0 check (discount >= 0);
