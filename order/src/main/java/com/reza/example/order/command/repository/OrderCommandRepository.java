package com.reza.example.order.command.repository;

import com.reza.example.order.command.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderCommandRepository extends JpaRepository<Order, Long> {
}
