package com.reza.product.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import com.reza.product.entity.Product;
import com.reza.product.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public Product getProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            log.info("Product lookup miss: id={}", id);
        } else {
            log.info("Product found: id={}", id);
        }
        return product;
    }

    public List<Product> getAllProduk() {
        List<Product> products = productRepository.findAll();
        log.info("Products listed: count={}", products.size());
        return products;
    }

    public Product createProduct(Product product) {
        Product saved = productRepository.save(product);
        log.info("Product created: id={}", saved.getId());
        return saved;
    }

    public Product updateProduct(Long id, Product product) {
        Product existingProduct = productRepository.findById(id).orElse(null);
        if (existingProduct == null) {
            log.info("Product update skipped: id={} not found", id);
            return null;
        }
        existingProduct.setNama(product.getNama());
        existingProduct.setHarga(product.getHarga());
        existingProduct.setDeskripsi(product.getDeskripsi());
        existingProduct.setJenisProduct(product.getJenisProduct());
        Product saved = productRepository.save(existingProduct);
        log.info("Product updated: id={}", id);
        return saved;
    }

    public List<Product> getProductsByJenisId(Long jenisProductId) {
        List<Product> products = productRepository.findByJenisProductId(jenisProductId);
        log.info("Products listed by category ID: categoryId={} count={}", jenisProductId, products.size());
        return products;
    }

    public List<Product> getProductsByNamaJenis(String namaJenis) {
        List<Product> products = productRepository.findByJenisProductNamaJenisIgnoreCase(namaJenis);
        log.info("Products listed by category name: count={}", products.size());
        return products;
    }

    public boolean deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            log.info("Product delete skipped: id={} not found", id);
            return false;
        }
        productRepository.deleteById(id);
        log.info("Product deleted: id={}", id);
        return true;
    }

}
