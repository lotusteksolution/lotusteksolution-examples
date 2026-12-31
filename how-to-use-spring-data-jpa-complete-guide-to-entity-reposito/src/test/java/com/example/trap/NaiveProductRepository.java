package com.example.trap;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NaiveProductRepository extends JpaRepository<NaiveProduct, Long> {
}
