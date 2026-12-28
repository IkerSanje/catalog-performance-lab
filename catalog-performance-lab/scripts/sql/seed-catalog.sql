BEGIN;

LOCK TABLE categories, products IN SHARE ROW EXCLUSIVE MODE;

INSERT INTO categories (name, slug)
SELECT
    'K6 Category ' || n,
    'k6-category-' || lpad(n::text, 3, '0')
FROM generate_series(1, 100) AS series(n)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (name, category_id)
SELECT
    'k6-product-' || lpad(series.n::text, 6, '0'),
    category.id
FROM generate_series(1, 100000) AS series(n)
JOIN categories AS category
    ON category.slug = 'k6-category-' || lpad((((series.n - 1) % 100) + 1)::text, 3, '0')
WHERE NOT EXISTS (
    SELECT 1
    FROM products AS existing
    WHERE existing.category_id = category.id
      AND existing.name = 'k6-product-' || lpad(series.n::text, 6, '0')
);

COMMIT;

ANALYZE categories;
ANALYZE products;

SELECT
    category.slug,
    count(product.id) AS product_count,
    min(product.id) AS min_product_id,
    max(product.id) AS max_product_id
FROM categories AS category
JOIN products AS product ON product.category_id = category.id
WHERE category.slug LIKE 'k6-category-%'
  AND product.name LIKE 'k6-product-%'
GROUP BY category.slug
ORDER BY category.slug;

SELECT product.id, product.name, product.category_id
FROM products AS product
JOIN categories AS category ON category.id = product.category_id
WHERE category.slug LIKE 'k6-category-%'
  AND product.name LIKE 'k6-product-%'
ORDER BY product.id
LIMIT 10;
