package com.example.cretec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.cretec.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}