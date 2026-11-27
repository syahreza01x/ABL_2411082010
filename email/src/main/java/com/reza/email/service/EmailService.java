package com.reza.email.service;

import com.reza.email.config.RabbitMQConfig;
import com.reza.email.dto.OrderEmailMessage;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${email.mail.from:}")
    private String from;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_EMAIL_QUEUE)
    public void receiveOrder(OrderEmailMessage message) {
        System.out.println(">>> [EMAIL] Pesan order diterima: " + message);

        if (message.getEmailPelanggan() == null || message.getEmailPelanggan().isBlank()) {
            System.out.println(">>> [EMAIL] Email pelanggan kosong, email TIDAK dikirim.");
            return;
        }

        String sender = (from != null && !from.isBlank()) ? from : mailUsername;
        if (sender == null || sender.isBlank()) {
            System.out.println(">>> [EMAIL] MAIL_USERNAME/MAIL_FROM belum dikonfigurasi, email TIDAK dikirim.");
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(sender);
            mail.setTo(message.getEmailPelanggan());
            mail.setSubject("Konfirmasi Order #" + message.getOrderId());
            mail.setText(buildBody(message));

            mailSender.send(mail);
            System.out.println(">>> [EMAIL] Email terkirim ke: " + message.getEmailPelanggan());
        } catch (Exception e) {
            System.out.println(">>> [EMAIL] GAGAL kirim email: " + e.getMessage());
        }
    }

    private String buildBody(OrderEmailMessage message) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        String totalFormatted = message.getTotal() != null ? currencyFormat.format(message.getTotal()) : "-";

        return "Halo " + (message.getNamaPelanggan() != null ? message.getNamaPelanggan() : "Pelanggan") + ",\n\n"
                + "Terima kasih, order Anda berhasil dibuat!\n\n"
                + "Detail Order:\n"
                + "- Order ID   : #" + message.getOrderId() + "\n"
                + "- Produk     : " + (message.getNamaProduk() != null ? message.getNamaProduk() : "-") + "\n"
                + "- Jumlah     : " + message.getJumlah() + "\n"
                + "- Total      : " + totalFormatted + "\n"
                + "- Tanggal    : " + message.getTanggal() + "\n\n"
                + "Salam,\nTim Microservices Store";
    }
}
