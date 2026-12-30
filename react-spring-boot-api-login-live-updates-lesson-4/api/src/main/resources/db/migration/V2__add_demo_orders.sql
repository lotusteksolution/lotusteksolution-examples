insert into products (name, category, price_cents) values
  ('Desk lamp', 'Home', 4900),
  ('Office chair', 'Home', 18900),
  ('Headphones', 'Audio', 12900),
  ('Speaker', 'Audio', 7900),
  ('Keyboard', 'Computers', 9900),
  ('Monitor', 'Computers', 27900);

-- 240 made-up orders spread over the last 12 months
with picks as (
  select n,
         1 + floor(random() * 6)::int as product_id,
         1 + floor(random() * 8)::int as customer,
         random() as luck
  from generate_series(1, 240) as n
)
insert into orders (order_date, customer, product_id, amount_cents, status)
select current_date - (240 - n) * 364 / 240,
       (array['Ava Stone', 'Ben Ortiz', 'Chloe Park', 'Dan Weber',
              'Elif Kaya', 'Femi Ade', 'Grace Lin', 'Hugo Silva'])[customer],
       products.id,
       price_cents,
       case when luck < 0.7 then 'paid' when luck < 0.9 then 'pending' else 'refunded' end
from picks
join products on products.id = picks.product_id
order by n;
