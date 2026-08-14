package com.example.orderservice.repository;

import com.example.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA generates the implementation at runtime -- no SQL to write
// for basic CRUD. Same behavior you already rely on in your other projects.
public interface OrderRepository extends JpaRepository<Order, Long> {
}
