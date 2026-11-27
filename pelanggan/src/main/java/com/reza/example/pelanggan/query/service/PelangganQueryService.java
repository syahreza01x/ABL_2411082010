package com.reza.example.pelanggan.query.service;

import com.reza.example.pelanggan.query.entity.PelangganRead;
import com.reza.example.pelanggan.query.repository.PelangganReadRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PelangganQueryService {

    private final PelangganReadRepository repository;

    public PelangganQueryService(PelangganReadRepository repository) {
        this.repository = repository;
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public List<PelangganRead> getAllPelanggan() {
        return repository.findAll();
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public Optional<PelangganRead> getPelangganById(Long id) {
        return repository.findById(id);
    }
}
