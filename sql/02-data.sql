insert into public.currencies (code, fullname, sign)
values ('USD','Доллар США','$'),
       ('EUR','Евро','€'),
       ('CAD','Канадский доллар','C$'),
       ('CNY','Юань Жэньминьби','¥'),
       ('RUB','Российский рубль','₽')
    on conflict (code) do nothing ;

INSERT INTO public.exchangerates (basecurrencyid, targetcurrencyid, rate)
VALUES (2,5,93.33),
       (4,5,12.4),
       (1,2,0.99),
       (3,1,0.70),
       (1,5,90.00),
       (3,5,58),
       (3,4,4.688)
on conflict (basecurrencyid,targetcurrencyid) do nothing ;
