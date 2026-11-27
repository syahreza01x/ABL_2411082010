package com.reza.example.order.query.controller;

import com.reza.example.order.query.entity.OrderView;
import com.reza.example.order.query.service.OrderQueryService;
import com.reza.example.order.vo.ResponseTemplate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
public class OrderQueryController {

    private final OrderQueryService orderQueryService;

    public OrderQueryController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping
    public ResponseEntity<List<OrderView>> getAllOrders() {
        return ResponseEntity.ok(orderQueryService.getAllOrders());
    }

    @GetMapping("/{id}")
    public List<ResponseTemplate> getOrderEntityById(@PathVariable Long id) {
        return orderQueryService.getOrderWithProdukById(id);
    }

    @GetMapping("/{id}/produk")
    public ResponseEntity<List<ResponseTemplate>> getOrderWithProdukById(@PathVariable Long id) {
        return ResponseEntity.ok(orderQueryService.getOrderWithProdukById(id));
    }
}
