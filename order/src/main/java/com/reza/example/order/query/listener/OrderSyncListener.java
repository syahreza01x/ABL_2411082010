package com.reza.example.order.query.listener;

import com.reza.example.order.config.RabbitMQConfig;
import com.reza.example.order.dto.OrderSyncMessage;
import com.reza.example.order.query.entity.OrderView;
import com.reza.example.order.query.service.OrderQueryService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderSyncListener {

    private final OrderQueryService orderQueryService;

    public OrderSyncListener(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @RabbitListener(queues = RabbitMQConfig.SYNC_QUEUE)
    public void handleSyncMessage(OrderSyncMessage message) {
        try {
            if ("SAVE".equalsIgnoreCase(message.getAction())) {
                OrderView view = new OrderView(
                        message.getId(),
                        message.getPelangganId(),
                        message.getProdukId(),
                        message.getJumlah(),
                        message.getTanggalTransaksi(),
                        message.getTotal()
                );
                orderQueryService.saveOrderView(view);
                System.out.println(">>> [CQRS SYNC] Sinkronisasi BERHASIL: Order ID " + message.getId() + " disimpan ke Read DB.");
            } else if ("DELETE".equalsIgnoreCase(message.getAction())) {
                orderQueryService.deleteOrderView(message.getId());
                System.out.println(">>> [CQRS SYNC] Sinkronisasi BERHASIL: Order ID " + message.getId() + " dihapus dari Read DB.");
            }
        } catch (Exception e) {
            System.err.println(">>> [CQRS SYNC] Gagal memproses event sinkronisasi: " + e.getMessage());
        }
    }
}
