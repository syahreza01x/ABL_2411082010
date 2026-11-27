package com.reza.product.query.listener;

import com.reza.product.config.RabbitMQConfig;
import com.reza.product.dto.ProdukSyncMessage;
import com.reza.product.query.entity.ProdukRead;
import com.reza.product.query.repository.ProdukReadRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProdukSyncListener {

    private final ProdukReadRepository readRepository;

    public ProdukSyncListener(ProdukReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.SYNC_QUEUE)
    @Transactional("readTransactionManager")
    public void handleSync(ProdukSyncMessage message) {
        if (message == null || message.getAction() == null) {
            return;
        }

        if (message.getAction() == ProdukSyncMessage.Action.SAVE) {
            ProdukRead read = new ProdukRead(
                    message.getId(),
                    message.getNama(),
                    message.getJenis(),
                    message.getHarga(),
                    message.getDeskripsi()
            );
            readRepository.save(read);
            System.out.println(">>> [PRODUK CQRS SYNC] Sinkronisasi BERHASIL: ID " + message.getId() + " disimpan ke Read DB.");
        } else if (message.getAction() == ProdukSyncMessage.Action.DELETE) {
            if (message.getId() != null && readRepository.existsById(message.getId())) {
                readRepository.deleteById(message.getId());
                System.out.println(">>> [PRODUK CQRS SYNC] Sinkronisasi BERHASIL: ID " + message.getId() + " dihapus dari Read DB.");
            }
        }
    }
}
