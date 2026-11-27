package com.reza.example.pelanggan.command.repository;

import com.reza.example.pelanggan.command.entity.PelangganWrite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PelangganWriteRepository extends JpaRepository<PelangganWrite, Long> {
}
