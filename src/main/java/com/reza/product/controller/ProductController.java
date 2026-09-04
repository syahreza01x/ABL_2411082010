package com.reza.product.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @GetMapping
    public String ping() {
        return "ping";
    }

    @GetMapping("/{id}")
    public String getProductById(@PathVariable("id") int id) {
        return "Product " + id;

    }
}