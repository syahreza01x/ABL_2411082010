package com.reza.example.pelanggan.dto;

import java.io.Serializable;

public class PelangganSyncMessage implements Serializable {

    public enum Action {
        SAVE,
        DELETE
    }

    private Action action;
    private Long id;
    private String username;
    private String nama;
    private String email;
    private String alamat;
    private String jenisKelamin;

    public PelangganSyncMessage() {
    }

    public PelangganSyncMessage(Action action, Long id, String nama, String email, String alamat, String jenisKelamin) {
        this(action, id, null, nama, email, alamat, jenisKelamin);
    }

    public PelangganSyncMessage(Action action, Long id, String username, String nama, String email, String alamat, String jenisKelamin) {
        this.action = action;
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.email = email;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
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

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }
}
