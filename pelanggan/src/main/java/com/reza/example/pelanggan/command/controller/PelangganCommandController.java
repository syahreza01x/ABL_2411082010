package com.reza.example.pelanggan.command.controller;

import com.reza.example.pelanggan.command.entity.PelangganWrite;
import com.reza.example.pelanggan.command.service.PelangganCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pelanggan")
public class PelangganCommandController {

    private final PelangganCommandService commandService;

    public PelangganCommandController(PelangganCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<PelangganWrite> createPelanggan(@RequestBody PelangganWrite pelanggan) {
        return ResponseEntity.ok(commandService.createPelanggan(pelanggan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PelangganWrite> updatePelanggan(@PathVariable Long id, @RequestBody PelangganWrite pelanggan) {
        try {
            return ResponseEntity.ok(commandService.updatePelanggan(id, pelanggan));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePelanggan(@PathVariable Long id) {
        try {
            commandService.deletePelanggan(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
