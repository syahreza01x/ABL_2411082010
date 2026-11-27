package com.reza.product.query.repository;

import com.reza.product.query.entity.ProdukRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProdukReadRepository extends JpaRepository<ProdukRead, Integer> {
}
