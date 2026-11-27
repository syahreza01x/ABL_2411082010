package com.reza.product.command.service;

import com.reza.product.command.entity.ProdukWrite;
import com.reza.product.command.repository.ProdukWriteRepository;
import com.reza.product.config.RabbitMQConfig;
import com.reza.product.dto.ProdukSyncMessage;
import java.util.Optional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return repository.findById(id).map(existing -> {
            existing.setNama(updated.getNama());
            existing.setJenis(updated.getJenis());
            existing.setHarga(updated.getHarga());
            existing.setDeskripsi(updated.getDeskripsi());
            ProdukWrite saved = repository.save(existing);
            sendSyncMessage(ProdukSyncMessage.Action.SAVE, saved);
            return saved;
        });
    }

    @Transactional("writeTransactionManager")
    public boolean deleteProduk(int id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        ProdukSyncMessage msg = new ProdukSyncMessage();
        msg.setAction(ProdukSyncMessage.Action.DELETE);
        msg.setId(id);
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, msg);
        System.out.println(">>> [PRODUK CQRS] Event sync DELETE dikirim ke queue untuk ID " + id);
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
            System.out.println(">>> [PRODUK CQRS] Event sync " + action + " dikirim ke queue untuk ID " + produk.getId());
        } catch (Exception e) {
            System.out.println(">>> [PRODUK CQRS] GAGAL kirim event sync: " + e.getMessage());
        }
    }
}
