-- Run on 8.0, while every old login still works.
ALTER USER 'shop_app'@'%' IDENTIFIED WITH caching_sha2_password BY 'app-secret';
ALTER USER 'root'@'%' IDENTIFIED WITH caching_sha2_password BY 'rehearsal-root';
ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY 'rehearsal-root';

DROP PROCEDURE shop.replica_lag;
CREATE PROCEDURE shop.replica_lag() SHOW REPLICA STATUS;

ALTER TABLE shop.products ADD UNIQUE KEY uq_sku (sku);
