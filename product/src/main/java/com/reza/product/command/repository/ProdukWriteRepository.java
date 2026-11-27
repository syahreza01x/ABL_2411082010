package com.reza.product.command.repository;

import com.reza.product.command.entity.ProdukWrite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProdukWriteRepository extends JpaRepository<ProdukWrite, Integer> {
}
