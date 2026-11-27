package com.reza.example.pelanggan.command.service;

import com.reza.example.pelanggan.command.entity.PelangganWrite;
import com.reza.example.pelanggan.command.repository.PelangganWriteRepository;
import com.reza.example.pelanggan.config.RabbitMQConfig;
import com.reza.example.pelanggan.dto.PelangganSyncMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PelangganCommandService {

    private final PelangganWriteRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public PelangganCommandService(PelangganWriteRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional("writeTransactionManager")
    public PelangganWrite createPelanggan(PelangganWrite pelanggan) {
        PelangganWrite saved = repository.save(pelanggan);
        sendSyncMessage(PelangganSyncMessage.Action.SAVE, saved);
        return saved;
    }

    @Transactional("writeTransactionManager")
    public PelangganWrite updatePelanggan(Long id, PelangganWrite updated) {
        PelangganWrite existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pelanggan tidak ditemukan dengan id: " + id));

        if (updated.getUsername() != null) {
            existing.setUsername(updated.getUsername());
        }
        existing.setNama(updated.getNama());
        existing.setEmail(updated.getEmail());
        existing.setAlamat(updated.getAlamat());
        existing.setJenis_kelamin(updated.getJenis_kelamin());

        PelangganWrite saved = repository.save(existing);
        sendSyncMessage(PelangganSyncMessage.Action.SAVE, saved);
        return saved;
    }

    @Transactional("writeTransactionManager")
    public void deletePelanggan(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Pelanggan tidak ditemukan dengan id: " + id);
        }
        repository.deleteById(id);
        PelangganSyncMessage msg = new PelangganSyncMessage();
        msg.setAction(PelangganSyncMessage.Action.DELETE);
        msg.setId(id);
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, msg);
        System.out.println(">>> [PELANGGAN CQRS] Event sync DELETE dikirim ke queue untuk ID " + id);
    }

    private void sendSyncMessage(PelangganSyncMessage.Action action, PelangganWrite pelanggan) {
        try {
            PelangganSyncMessage msg = new PelangganSyncMessage(
                    action,
                    pelanggan.getId(),
                    pelanggan.getUsername(),
                    pelanggan.getNama(),
                    pelanggan.getEmail(),
                    pelanggan.getAlamat(),
                    pelanggan.getJenis_kelamin()
            );
            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE, msg);
            System.out.println(">>> [PELANGGAN CQRS] Event sync " + action + " dikirim ke queue untuk ID " + pelanggan.getId());
        } catch (Exception e) {
            System.out.println(">>> [PELANGGAN CQRS] GAGAL kirim event sync: " + e.getMessage());
        }
    }
}
