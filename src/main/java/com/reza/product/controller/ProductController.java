package com.reza.product.controller;
import org.springframework.web.bind.annotation.RestController;
import com.reza.product.entity.Product;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Product> getProductById(@PathVariable("id") int id) {
        if (id==1) {
            return ResponseEntity.ok(
                new Product(1, "Mouse", 10000, "Mouse gaming")
            );
        }
        return null;

    }
}