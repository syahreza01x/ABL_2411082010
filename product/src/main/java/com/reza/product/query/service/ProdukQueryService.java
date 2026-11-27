package com.reza.product.query.service;

import com.reza.product.query.entity.ProdukRead;
import com.reza.product.query.repository.ProdukReadRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdukQueryService {

    private final ProdukReadRepository repository;

    public ProdukQueryService(ProdukReadRepository repository) {
        this.repository = repository;
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public List<ProdukRead> getAllProduk() {
        return repository.findAll();
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public Optional<ProdukRead> getProdukById(int id) {
        return repository.findById(id);
    }
}
