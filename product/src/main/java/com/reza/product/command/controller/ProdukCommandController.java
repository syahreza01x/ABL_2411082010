package com.reza.product.command.controller;

import com.reza.product.command.entity.ProdukWrite;
import com.reza.product.command.service.ProdukCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produk")
public class ProdukCommandController {

    private final ProdukCommandService commandService;

    public ProdukCommandController(ProdukCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<ProdukWrite> createProduk(@RequestBody ProdukWrite produk) {
        return ResponseEntity.ok(commandService.createProduk(produk));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdukWrite> updateProduk(@PathVariable("id") int id, @RequestBody ProdukWrite produk) {
        return commandService.updateProduk(id, produk)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduk(@PathVariable("id") int id) {
        if (!commandService.deleteProduk(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
