-- Run once after creating at least one business through the backend API.
INSERT INTO categories (id, version, last_updated_at, name, description)
SELECT UUID(), 0, CURRENT_TIMESTAMP(6), 'Electronics', 'Gadgets'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Electronics');
INSERT INTO categories (id, version, last_updated_at, name, description)
SELECT UUID(), 0, CURRENT_TIMESTAMP(6), 'Books', 'Reading'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Books');

SET @sample_business_id = (SELECT id FROM businesses ORDER BY id LIMIT 1);
SET @electronics_category_id = (SELECT id FROM categories WHERE name = 'Electronics' ORDER BY id LIMIT 1);
SET @mouse_id = UUID();
INSERT INTO products (id, version, last_updated_at, business_id, name, description, stock, price)
SELECT @mouse_id, 0, CURRENT_TIMESTAMP(6), @sample_business_id, 'Wireless Mouse', '2.4 GHz mouse', '50', 599.00
WHERE @sample_business_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM products WHERE business_id = @sample_business_id AND name = 'Wireless Mouse');
SET @mouse_id = (SELECT id FROM products WHERE business_id = @sample_business_id AND name = 'Wireless Mouse' ORDER BY id LIMIT 1);
INSERT INTO product_categories (id, version, last_updated_at, product_id, category_id)
SELECT UUID(), 0, CURRENT_TIMESTAMP(6), @mouse_id, @electronics_category_id
WHERE @mouse_id IS NOT NULL
  AND @electronics_category_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM product_categories
    WHERE product_id = @mouse_id AND category_id = @electronics_category_id
  );
