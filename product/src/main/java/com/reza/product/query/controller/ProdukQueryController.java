package com.reza.product.query.controller;

import com.reza.product.query.entity.ProdukRead;
import com.reza.product.query.service.ProdukQueryService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produk")
public class ProdukQueryController {

    private final ProdukQueryService queryService;

    public ProdukQueryController(ProdukQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<List<ProdukRead>> getAllProduk() {
        return ResponseEntity.ok(queryService.getAllProduk());
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ProdukRead> getProdukById(@PathVariable("id") int id) {
        return queryService.getProdukById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
