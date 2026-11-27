package com.reza.example.order.dto;

import java.time.LocalDate;

public class OrderSyncMessage {

    private String action; // "SAVE" atau "DELETE"
    private Long id;
    private Long pelangganId;
    private Long produkId;
    private Integer jumlah;
    private Double total;
    private LocalDate tanggalTransaksi;

    public OrderSyncMessage() {
    }

    public OrderSyncMessage(String action, Long id, Long pelangganId, Long produkId,
                            Integer jumlah, Double total, LocalDate tanggalTransaksi) {
        this.action = action;
        this.id = id;
        this.pelangganId = pelangganId;
        this.produkId = produkId;
        this.jumlah = jumlah;
        this.total = total;
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public static OrderSyncMessage save(Long id, Long pelangganId, Long produkId,
                                        Integer jumlah, Double total, LocalDate tanggalTransaksi) {
        return new OrderSyncMessage("SAVE", id, pelangganId, produkId, jumlah, total, tanggalTransaksi);
    }

    public static OrderSyncMessage delete(Long id) {
        return new OrderSyncMessage("DELETE", id, null, null, null, null, null);
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(Long pelangganId) {
        this.pelangganId = pelangganId;
    }

    public Long getProdukId() {
        return produkId;
    }

    public void setProdukId(Long produkId) {
        this.produkId = produkId;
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

    public LocalDate getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(LocalDate tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }
}
