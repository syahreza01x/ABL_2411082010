package com.reza.product.query.service;

import com.reza.product.query.entity.ProdukRead;
import com.reza.product.query.repository.ProdukReadRepository;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ProdukQueryService {

    private final ProdukReadRepository repository;

    public ProdukQueryService(ProdukReadRepository repository) {
        this.repository = repository;
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public List<ProdukRead> getAllProduk() {
        List<ProdukRead> products = repository.findAll();
        log.info("CQRS products listed: count={}", products.size());
        return products;
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public Optional<ProdukRead> getProdukById(int id) {
        Optional<ProdukRead> product = repository.findById(id);
        log.info("CQRS product lookup: id={} found={}", id, product.isPresent());
        return product;
    }
}
