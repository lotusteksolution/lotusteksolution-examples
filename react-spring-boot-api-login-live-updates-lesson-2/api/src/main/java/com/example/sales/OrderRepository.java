package com.example.sales;

import java.util.List;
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
}
