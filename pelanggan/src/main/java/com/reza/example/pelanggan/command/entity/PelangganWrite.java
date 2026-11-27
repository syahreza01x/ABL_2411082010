package com.reza.example.pelanggan.command.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PELANGGAN_WRITE")
public class PelangganWrite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(nullable = false)
    private String nama;

    private String email;

    @Column(nullable = false)
    private String alamat;

    @Column(nullable = false)
    private String jenis_kelamin;

    public PelangganWrite() {
    }

    public PelangganWrite(Long id, String nama, String email, String alamat, String jenis_kelamin) {
        this(id, null, nama, email, alamat, jenis_kelamin);
    }

    public PelangganWrite(Long id, String username, String nama, String email, String alamat, String jenis_kelamin) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.email = email;
        this.alamat = alamat;
        this.jenis_kelamin = jenis_kelamin;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getJenis_kelamin() {
        return jenis_kelamin;
    }

    public void setJenis_kelamin(String jenis_kelamin) {
        this.jenis_kelamin = jenis_kelamin;
    }
}
