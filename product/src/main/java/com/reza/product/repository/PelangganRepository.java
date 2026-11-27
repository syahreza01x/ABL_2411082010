package com.reza.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reza.product.entity.Pelanggan;

import java.util.List;
import java.util.Optional;

@Repository
public interface PelangganRepository extends JpaRepository<Pelanggan, Long> {

    List<Pelanggan> findByNamaContainingIgnoreCase(String nama);

    Optional<Pelanggan> findByEmail(String email);
}
