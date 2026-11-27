package com.reza.example.order.query.repository;

import com.reza.example.order.query.entity.OrderView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderQueryRepository extends JpaRepository<OrderView, Long> {
}
