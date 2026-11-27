package com.reza.email.dto;

import java.time.LocalDate;

public class OrderEmailMessage {

    private Long orderId;
    private String namaPelanggan;
    private String emailPelanggan;
    private String namaProduk;
    private Integer jumlah;
    private Double total;
    private LocalDate tanggal;

    public OrderEmailMessage() {
    }

    public OrderEmailMessage(Long orderId, String namaPelanggan, String emailPelanggan,
            String namaProduk, Integer jumlah, Double total, LocalDate tanggal) {
        this.orderId = orderId;
        this.namaPelanggan = namaPelanggan;
        this.emailPelanggan = emailPelanggan;
        this.namaProduk = namaProduk;
        this.jumlah = jumlah;
        this.total = total;
        this.tanggal = tanggal;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getEmailPelanggan() {
        return emailPelanggan;
    }

    public void setEmailPelanggan(String emailPelanggan) {
        this.emailPelanggan = emailPelanggan;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    @Override
    public String toString() {
        return "OrderEmailMessage{" +
                "orderId=" + orderId +
                ", namaPelanggan='" + namaPelanggan + '\'' +
                ", emailPelanggan='" + emailPelanggan + '\'' +
                ", namaProduk='" + namaProduk + '\'' +
                ", jumlah=" + jumlah +
                ", total=" + total +
                ", tanggal=" + tanggal +
                '}';
    }
}
