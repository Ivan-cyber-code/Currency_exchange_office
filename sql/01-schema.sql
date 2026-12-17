create table if not exists currencies
(
    id       serial primary key,
    Code     VARCHAR(128) unique not null,
    fullname varchar(128)        not null,
    sign     varchar(128)
);

create table if not exists exchangerates
(
    id               serial primary key,
    basecurrencyid   integer not null references currencies (id),
    targetcurrencyid integer not null references currencies (id),
    rate             numeric(12,6),
    unique (basecurrencyid,targetcurrencyid)
);