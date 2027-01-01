package com.lotustek.orders;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByOwnerId(String ownerId);

    Optional<Order> findByIdAndOwnerId(Long id, String ownerId);
}
