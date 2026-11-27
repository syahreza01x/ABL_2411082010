package com.reza.example.order.query.service;

import com.reza.example.order.command.entity.Order;
import com.reza.example.order.query.entity.OrderView;
import com.reza.example.order.query.repository.OrderQueryRepository;
import com.reza.example.order.vo.Pelanggan;
import com.reza.example.order.vo.Produk;
import com.reza.example.order.vo.ResponseTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderQueryService {

    private final OrderQueryRepository orderQueryRepository;
    private final DiscoveryClient discoveryClient;
    private final RestTemplate restTemplate;

    public OrderQueryService(OrderQueryRepository orderQueryRepository,
                             DiscoveryClient discoveryClient,
                             RestTemplate restTemplate) {
        this.orderQueryRepository = orderQueryRepository;
        this.discoveryClient = discoveryClient;
        this.restTemplate = restTemplate;
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public List<OrderView> getAllOrders() {
        return orderQueryRepository.findAll();
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public Optional<OrderView> getOrderById(Long id) {
        return orderQueryRepository.findById(id);
    }

    @Transactional(value = "readTransactionManager", readOnly = true)
    public List<ResponseTemplate> getOrderWithProdukById(Long id) {
        OrderView view = getOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order tidak ditemukan di Read DB: " + id));

        Produk produk = getProdukById(view.getProdukId());
        Pelanggan pelanggan = getPelanggan(view.getPelangganId());

        Order order = new Order(
                view.getId(),
                view.getPelangganId(),
                view.getProdukId(),
                view.getJumlah(),
                view.getTanggalTransaksi(),
                view.getTotal()
        );

        ResponseTemplate response = new ResponseTemplate();
        response.setOrder(order);
        response.setProduk(produk);
        response.setPelanggan(pelanggan);

        return List.of(response);
    }

    @Transactional("readTransactionManager")
    public void saveOrderView(OrderView view) {
        orderQueryRepository.save(view);
    }

    @Transactional("readTransactionManager")
    public void deleteOrderView(Long id) {
        orderQueryRepository.deleteById(id);
    }

    private Produk getProdukById(Long produkId) {
        if (produkId == null) {
            return null;
        }
        List<ServiceInstance> instances = discoveryClient.getInstances("PRODUK");
        if (instances.isEmpty()) {
            return null;
        }
        try {
            return restTemplate.getForObject(
                    instances.get(0).getUri() + "/api/produk/" + produkId,
                    Produk.class
            );
        } catch (RestClientException e) {
            return null;
        }
    }

    private Pelanggan getPelanggan(Long pelangganId) {
        if (pelangganId == null) {
            return null;
        }
        try {
            List<ServiceInstance> instances = discoveryClient.getInstances("PELANGGAN");
            if (instances.isEmpty()) {
                return null;
            }
            return restTemplate.getForObject(
                    instances.get(0).getUri() + "/api/pelanggan/" + pelangganId,
                    Pelanggan.class);
        } catch (RestClientException e) {
            return null;
        }
    }
}
