package com.reza.product.dto;

import java.io.Serializable;

public class ProdukSyncMessage implements Serializable {

    public enum Action {
        SAVE,
        DELETE
    }

    private Action action;
    private Integer id;
    private String nama;
    private String jenis;
    private double harga;
    private String deskripsi;

    public ProdukSyncMessage() {
    }

    public ProdukSyncMessage(Action action, Integer id, String nama, String jenis, double harga, String deskripsi) {
        this.action = action;
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.harga = harga;
        this.deskripsi = deskripsi;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
}
