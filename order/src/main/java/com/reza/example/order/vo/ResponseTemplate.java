package com.reza.example.order.vo;

import com.reza.example.order.command.entity.Order;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"produk", "pelanggan", "order"})
public class ResponseTemplate {

    private Produk produk;
    private Pelanggan pelanggan;
    private Order order;

    public ResponseTemplate() {
    }

    public ResponseTemplate(Order order, Produk produk, Pelanggan pelanggan) {
        this.order = order;
        this.produk = produk;
        this.pelanggan = pelanggan;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }
}

