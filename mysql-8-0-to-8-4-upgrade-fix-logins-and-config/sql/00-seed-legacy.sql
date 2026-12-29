-- A small 8.0 database with the habits that break on 8.4.
CREATE USER 'shop_app'@'%' IDENTIFIED BY 'app-secret';
CREATE DATABASE shop;
GRANT ALL ON shop.* TO 'shop_app'@'%';

CREATE TABLE shop.products (id INT PRIMARY KEY, sku VARCHAR(20) NOT NULL, KEY idx_sku (sku));
CREATE TABLE shop.stock (sku VARCHAR(20), qty INT, CONSTRAINT fk_stock_sku FOREIGN KEY (sku) REFERENCES shop.products (sku));
CREATE TABLE shop.reviews (product_id INT, CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES shop.products (id));
INSERT INTO shop.products VALUES (1, 'MUG-01');
INSERT INTO shop.stock VALUES ('MUG-01', 12);

CREATE PROCEDURE shop.replica_lag() SHOW SLAVE STATUS;
