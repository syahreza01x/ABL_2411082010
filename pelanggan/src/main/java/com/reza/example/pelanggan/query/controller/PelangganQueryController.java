package com.reza.example.pelanggan.query.controller;

import com.reza.example.pelanggan.query.entity.PelangganRead;
import com.reza.example.pelanggan.query.service.PelangganQueryService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pelanggan")
public class PelangganQueryController {

    private final PelangganQueryService queryService;

    public PelangganQueryController(PelangganQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<?> getAllPelanggan(HttpServletRequest request) {
        String role = (String) request.getAttribute("Role");
        String user = (String) request.getAttribute("User");

        // Jika tidak menyertakan token: tolak dengan 401 Unauthorized
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "error", "Akses ditolak: Memerlukan token autentikasi (Bearer token). Silakan login terlebih dahulu."
            ));
        }

        // Role 'pelanggan': hanya boleh melihat data profil milik diri sendiri
        if ("pelanggan".equalsIgnoreCase(role)) {
            List<PelangganRead> ownData = queryService.getAllPelanggan().stream()
                    .filter(p -> isOwner(p, user))
                    .toList();
            return ResponseEntity.ok(ownData);
        }

        // Role 'Admin': bebas melihat semua data
        return ResponseEntity.ok(queryService.getAllPelanggan());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPelangganById(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("Role");
        String user = (String) request.getAttribute("User");

        return queryService.getPelangganById(id)
                .map(p -> {
                    // Role 'pelanggan' dibatasi hanya bisa melihat datanya sendiri
                    if ("pelanggan".equalsIgnoreCase(role) && !isOwner(p, user)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                                "error", "Akses ditolak: Anda hanya dapat melihat data profil Anda sendiri"
                        ));
                    }
                    return ResponseEntity.ok(p);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private boolean isOwner(PelangganRead p, String user) {
        if (user == null || user.isBlank()) {
            return false;
        }
        return user.equalsIgnoreCase(p.getUsername()) || user.equalsIgnoreCase(p.getNama());
    }
}
