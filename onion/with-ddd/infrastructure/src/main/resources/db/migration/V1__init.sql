-- Mỗi bounded context một schema. Cố ý không có khoá ngoại nối hai schema: hai context chỉ nói chuyện
-- qua InventoryApi. Cái giá: database không còn chặn được một dòng đơn trỏ tới SKU không tồn tại.
create schema inventory;
create schema ordering;

create table inventory.products (
    sku          varchar(32)  primary key,
    name         varchar(200) not null,
    price        bigint       not null check (price > 0),
    discontinued boolean      not null,
    version      bigint       not null
);

create table inventory.stock_items (
    sku      varchar(32) primary key references inventory.products (sku),
    on_hand  bigint      not null,
    reserved bigint      not null,
    -- Lưới an toàn cuối cùng. Quy tắc này do StockItem giữ.
    check (reserved >= 0 and reserved <= on_hand)
);

create sequence ordering.order_number_seq;

create table ordering.orders (
    order_number      varchar(20)  primary key,
    status            varchar(20)  not null,
    customer_email    varchar(254) not null,
    recipient_name    varchar(100) not null,
    phone             varchar(20)  not null,
    street            varchar(200) not null,
    city              varchar(100) not null,
    total             bigint       not null,
    payment_reference varchar(100),
    created_at        timestamptz  not null,
    version           bigint       not null
);

create table ordering.order_lines (
    id           bigint       generated always as identity primary key,
    order_number varchar(20)  not null references ordering.orders (order_number),
    sku          varchar(32)  not null,
    product_name varchar(200) not null,
    unit_price   bigint       not null,
    quantity     integer      not null check (quantity between 1 and 10000),
    unique (order_number, sku)
);

create table ordering.payment_attempts (
    idempotency_key   varchar(100) primary key,
    order_number      varchar(20)  not null references ordering.orders (order_number),
    payment_reference varchar(100),
    decline_reason    varchar(200),
    -- Mỗi lần thử hoặc thu được tiền, hoặc bị từ chối.
    check ((payment_reference is null) <> (decline_reason is null))
);
