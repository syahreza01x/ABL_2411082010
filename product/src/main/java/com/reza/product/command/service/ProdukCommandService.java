package com.reza.product.command.service;

import com.reza.product.command.entity.ProdukWrite;
import com.reza.product.command.repository.ProdukWriteRepository;
import com.reza.product.config.RabbitMQConfig;
import com.reza.product.dto.ProdukSyncMessage;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ProdukCommandService {

    private final ProdukWriteRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public ProdukCommandService(ProdukWriteRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional("writeTransactionManager")
    public ProdukWrite createProduk(ProdukWrite produk) {
        ProdukWrite saved = repository.save(produk);
        sendSyncMessage(ProdukSyncMessage.Action.SAVE, saved);
        return saved;
    }

    @Transactional("writeTransactionManager")
    public Optional<ProdukWrite> updateProduk(int id, ProdukWrite updated) {
        Optional<ProdukWrite> result = repository.findById(id).map(existing -> {
            existing.setNama(updated.getNama());
            existing.setJenis(updated.getJenis());
            existing.setHarga(updated.getHarga());
            existing.setDeskripsi(updated.getDeskripsi());
            ProdukWrite saved = repository.save(existing);
            sendSyncMessage(ProdukSyncMessage.Action.SAVE, saved);
            return saved;
        });
        if (result.isEmpty()) {
            log.info("Product update skipped: id={} not found", id);
        }
        return result;
    }

    @Transactional("writeTransactionManager")
    public boolean deleteProduk(int id) {
        if (!repository.existsById(id)) {
            log.info("Product delete skipped: id={} not found", id);
            return false;
        }
        repository.deleteById(id);
        ProdukSyncMessage msg = new ProdukSyncMessage();
        msg.setAction(ProdukSyncMessage.Action.DELETE);
        msg.setId(id);
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, msg);
        log.info("Product sync event published: action=DELETE id={}", id);
        return true;
    }

    private void sendSyncMessage(ProdukSyncMessage.Action action, ProdukWrite produk) {
        try {
            ProdukSyncMessage msg = new ProdukSyncMessage(
                    action,
                    produk.getId(),
                    produk.getNama(),
                    produk.getJenis(),
                    produk.getHarga(),
                    produk.getDeskripsi()
            );
            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, msg);
            log.info("Product sync event published: action={} id={}", action, produk.getId());
        } catch (Exception e) {
            log.error("Product sync event publish failed: action={} id={} errorType={}",
                    action, produk.getId(), e.getClass().getSimpleName());
        }
    }
}
