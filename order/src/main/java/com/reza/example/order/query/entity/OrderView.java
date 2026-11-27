package com.reza.example.order.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "orders_read")
public class OrderView {

    @Id
    private Long id;

    private Long produkId;
    private Long pelangganId;
    private Integer jumlah;
    private LocalDate tanggalTransaksi;
    private Double total;

    public OrderView() {
    }

    public OrderView(Long id, Long pelangganId, Long produkId, Integer jumlah, LocalDate tanggalTransaksi, Double total) {
        this.id = id;
        this.pelangganId = pelangganId;
        this.produkId = produkId;
        this.jumlah = jumlah;
        this.tanggalTransaksi = tanggalTransaksi;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProdukId() {
        return produkId;
    }

    public void setProdukId(Long produkId) {
        this.produkId = produkId;
    }

    public Long getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(Long pelangganId) {
        this.pelangganId = pelangganId;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDate getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(LocalDate tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
