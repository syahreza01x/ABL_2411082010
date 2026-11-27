package com.reza.example.pelanggan.query.listener;

import com.reza.example.pelanggan.config.RabbitMQConfig;
import com.reza.example.pelanggan.dto.PelangganSyncMessage;
import com.reza.example.pelanggan.query.entity.PelangganRead;
import com.reza.example.pelanggan.query.repository.PelangganReadRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PelangganSyncListener {

    private final PelangganReadRepository readRepository;

    public PelangganSyncListener(PelangganReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.SYNC_QUEUE)
    @Transactional("readTransactionManager")
    public void handleSync(PelangganSyncMessage message) {
        if (message == null || message.getAction() == null) {
            return;
        }

        if (message.getAction() == PelangganSyncMessage.Action.SAVE) {
            PelangganRead read = new PelangganRead(
                    message.getId(),
                    message.getUsername(),
                    message.getNama(),
                    message.getEmail(),
                    message.getAlamat(),
                    message.getJenisKelamin()
            );
            readRepository.save(read);
            System.out.println(">>> [PELANGGAN CQRS SYNC] Sinkronisasi BERHASIL: ID " + message.getId() + " disimpan ke Read DB.");
        } else if (message.getAction() == PelangganSyncMessage.Action.DELETE) {
            if (message.getId() != null && readRepository.existsById(message.getId())) {
                readRepository.deleteById(message.getId());
                System.out.println(">>> [PELANGGAN CQRS SYNC] Sinkronisasi BERHASIL: ID " + message.getId() + " dihapus dari Read DB.");
            }
        }
    }
}
