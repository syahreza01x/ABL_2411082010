package com.reza.example.order.command.service;

import com.reza.example.order.command.entity.Order;
import com.reza.example.order.command.repository.OrderCommandRepository;
import com.reza.example.order.config.RabbitMQConfig;
import com.reza.example.order.dto.OrderEmailMessage;
import com.reza.example.order.dto.OrderSyncMessage;
import com.reza.example.order.vo.Pelanggan;
import com.reza.example.order.vo.Produk;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderCommandService {

    private final OrderCommandRepository orderCommandRepository;
    private final DiscoveryClient discoveryClient;
    private final RestTemplate restTemplate;
    private final RabbitTemplate rabbitTemplate;

    public OrderCommandService(OrderCommandRepository orderCommandRepository,
                               DiscoveryClient discoveryClient,
                               RestTemplate restTemplate,
                               RabbitTemplate rabbitTemplate) {
        this.orderCommandRepository = orderCommandRepository;
        this.discoveryClient = discoveryClient;
        this.restTemplate = restTemplate;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional("writeTransactionManager")
    public Order createOrder(Order order) {
        Produk produk = getProdukById(order.getProdukId());
        if (order.getJumlah() == null) {
            throw new IllegalArgumentException("jumlah wajib diisi");
        }
        order.setTotal(produk.getHarga() * order.getJumlah());

        Pelanggan pelanggan = getPelanggan(order.getPelangganId());
        Order saved = orderCommandRepository.save(order);

        // 1. Kirim notifikasi email via RabbitMQ
        publishOrderEmail(saved, produk, pelanggan);

        // 2. CQRS: Kirim event sinkronisasi ke Queue untuk Read DB
        publishSyncMessage(OrderSyncMessage.save(
                saved.getId(),
                saved.getPelangganId(),
                saved.getProdukId(),
                saved.getJumlah(),
                saved.getTotal(),
                saved.getTanggalTransaksi()
        ));

        return saved;
    }

    @Transactional("writeTransactionManager")
    public Optional<Order> updateOrder(Long id, Order order) {
        if (!orderCommandRepository.existsById(id)) {
            return Optional.empty();
        }
        Produk produk = getProdukById(order.getProdukId());
        if (order.getJumlah() == null) {
            throw new IllegalArgumentException("jumlah wajib diisi");
        }
        order.setId(id);
        order.setTotal(produk.getHarga() * order.getJumlah());

        Order updated = orderCommandRepository.save(order);

        publishSyncMessage(OrderSyncMessage.save(
                updated.getId(),
                updated.getPelangganId(),
                updated.getProdukId(),
                updated.getJumlah(),
                updated.getTotal(),
                updated.getTanggalTransaksi()
        ));

        return Optional.of(updated);
    }

    @Transactional("writeTransactionManager")
    public boolean deleteOrder(Long id) {
        if (!orderCommandRepository.existsById(id)) {
            return false;
        }
        orderCommandRepository.deleteById(id);

        publishSyncMessage(OrderSyncMessage.delete(id));
        return true;
    }

    private void publishSyncMessage(OrderSyncMessage message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, message);
            System.out.println(">>> [CQRS] Event sync dikirim ke queue '" + RabbitMQConfig.SYNC_QUEUE + "' (Action: " + message.getAction() + ", Order ID: " + message.getId() + ")");
        } catch (Exception e) {
            System.out.println(">>> [CQRS] Gagal kirim event sync: " + e.getMessage());
        }
    }

    private void publishOrderEmail(Order order, Produk produk, Pelanggan pelanggan) {
        try {
            String namaPelanggan = (pelanggan != null) ? pelanggan.getNama() : null;
            String emailTujuan = (pelanggan != null) ? pelanggan.getEmail() : null;
            LocalDate tanggal = order.getTanggalTransaksi() != null ? order.getTanggalTransaksi() : LocalDate.now();

            OrderEmailMessage message = new OrderEmailMessage(
                    order.getId(),
                    namaPelanggan,
                    emailTujuan,
                    produk != null ? produk.getNama() : null,
                    order.getJumlah(),
                    order.getTotal(),
                    tanggal);

            rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_QUEUE, message);
            System.out.println(">>> [ORDER] Notifikasi order dikirim ke queue '" + RabbitMQConfig.ORDER_QUEUE + "': " + emailTujuan);
        } catch (Exception e) {
            System.out.println(">>> [ORDER] Gagal mengirim notifikasi order: " + e.getMessage());
        }
    }

    private Produk getProdukById(Long produkId) {
        if (produkId == null) {
            throw new IllegalArgumentException("produkId wajib diisi");
        }
        List<ServiceInstance> instances = discoveryClient.getInstances("PRODUK");
        if (instances.isEmpty()) {
            throw new IllegalStateException("Service PRODUK tidak tersedia");
        }
        try {
            Produk produk = restTemplate.getForObject(
                    instances.get(0).getUri() + "/api/produk/" + produkId,
                    Produk.class
            );
            if (produk == null) {
                throw new IllegalArgumentException("Produk tidak ditemukan: " + produkId);
            }
            return produk;
        } catch (RestClientException e) {
            throw new IllegalArgumentException("Produk tidak ditemukan: " + produkId);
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
