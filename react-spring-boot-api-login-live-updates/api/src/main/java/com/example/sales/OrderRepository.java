package com.example.sales;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

  private static final String SELECT_ORDER = """
      select 'ORD-' || orders.id as id, order_date as date, customer,
             products.name as product, category, amount_cents, status
      from orders
      join products on products.id = orders.product_id
      """;

  private final JdbcClient jdbc;

  public OrderRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public List<Order> findLastDays(int days) {
    return jdbc.sql(SELECT_ORDER + " where order_date > current_date - :days order by orders.id desc")
        .param("days", days)
        .query(Order.class)
        .list();
  }

  /** Saves a paid order at the product's own price. Empty when there is no such product. */
  public Optional<Order> add(NewOrder order) {
    return jdbc.sql("""
            insert into orders (customer, product_id, amount_cents, status)
            select :customer, id, price_cents, 'paid' from products where name = :product
            returning id
            """)
        .param("customer", order.customer())
        .param("product", order.product())
        .query(Long.class)
        .optional()
        .map(id -> jdbc.sql(SELECT_ORDER + " where orders.id = :id")
            .param("id", id)
            .query(Order.class)
            .single());
  }
}
