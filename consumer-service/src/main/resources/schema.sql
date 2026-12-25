CREATE TABLE IF NOT EXISTS categories (
  id VARCHAR(36) NOT NULL PRIMARY KEY,
  version BIGINT NOT NULL,
  last_updated_at DATETIME(6) NOT NULL,
  name VARCHAR(150) NOT NULL,
  description TEXT
);
CREATE TABLE IF NOT EXISTS products (
  id VARCHAR(36) NOT NULL PRIMARY KEY,
  version BIGINT NOT NULL,
  last_updated_at DATETIME(6) NOT NULL,
  business_id VARCHAR(36) NOT NULL,
  name VARCHAR(200) NOT NULL,
  description TEXT,
  stock VARCHAR(100) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  INDEX ix_products_name (name)
);
CREATE TABLE IF NOT EXISTS product_categories (
  id VARCHAR(36) NOT NULL PRIMARY KEY,
  version BIGINT NOT NULL,
  last_updated_at DATETIME(6) NOT NULL,
  product_id VARCHAR(36) NOT NULL,
  category_id VARCHAR(36) NOT NULL,
  CONSTRAINT uk_product_category UNIQUE (product_id, category_id),
  CONSTRAINT fk_product_categories_product FOREIGN KEY (product_id) REFERENCES products(id),
  CONSTRAINT fk_product_categories_category FOREIGN KEY (category_id) REFERENCES categories(id)
);
CREATE TABLE IF NOT EXISTS addresses (
  id VARCHAR(36) NOT NULL PRIMARY KEY,
  version BIGINT NOT NULL,
  last_updated_at DATETIME(6) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  full_name VARCHAR(150) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  address VARCHAR(500) NOT NULL,
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  pin_code VARCHAR(10) NOT NULL,
  is_default BOOLEAN NOT NULL,
  INDEX ix_addresses_user_id (user_id)
);
