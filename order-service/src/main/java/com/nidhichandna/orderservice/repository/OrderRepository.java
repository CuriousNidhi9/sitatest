package com.nidhichandna.orderservice.repository;


import com.nidhichandna.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
