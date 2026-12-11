package com.reza.product.query.listener;

import com.reza.product.config.RabbitMQConfig;
import com.reza.product.dto.ProdukSyncMessage;
import com.reza.product.query.entity.ProdukRead;
import com.reza.product.query.repository.ProdukReadRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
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
            log.info("Product sync event applied: action=SAVE id={}", message.getId());
        } else if (message.getAction() == ProdukSyncMessage.Action.DELETE) {
            if (message.getId() != null && readRepository.existsById(message.getId())) {
                readRepository.deleteById(message.getId());
                log.info("Product sync event applied: action=DELETE id={}", message.getId());
            }
        }
    }
}
