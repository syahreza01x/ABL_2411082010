package com.reza.example.pelanggan.query.repository;

import com.reza.example.pelanggan.query.entity.PelangganRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PelangganReadRepository extends JpaRepository<PelangganRead, Long> {
}
