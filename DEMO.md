# Panduan Demo Praktikum Arsitektur Microservices (ABL_2411082010)

Dokumen ini berisi panduan skenario demo langkah demi langkah untuk pengujian dosen.

---

## 1. Alur Urutan Pengujian

1. **Infrastruktur & Service Registry (Eureka Server :8761)**
2. **Pengujian CRUD Produk (Port 8081 / Gateway :9001, CQRS)**
3. **Pengujian CRUD Pelanggan (Port 8082 / Gateway :9001, CQRS)**
4. **Pengujian CRUD Order Publik (Port 8083 / Gateway :9001, Kalkulasi Total Server & Notifikasi Email Async)**
5. **Pengujian Bukti Fisik CQRS (Dual Database H2 per Service + RabbitMQ)**
6. **Pengujian Auth Service & Keamanan (Register, Login JWT exp 600s, Proteksi `/api/order/secure`, dan Data Isolation Pelanggan)**

---

## 2. Cara Menjalankan Demo

### Pilihan A: Menggunakan Script Otomatis (Direkomendasikan)
Jalankan file batch:
```cmd
_run\demo.bat
```
Atau dari Git Bash:
```bash
bash _run/demo.sh
```
*Script akan berjalan per fase dan berhenti sejenak (`[Tekan ENTER untuk lanjut...]`) agar Anda sempat menjelaskan ke dosen.*

---

### Pilihan B: Menggunakan Postman Collection
1. Buka Postman.
2. Import file dari folder `_run/postman/`:
   - `ABL_CQRS.postman_collection.json`
   - `ABL_CQRS.postman_environment.json`
3. Pilih environment **ABL CQRS (Local)** di pojok kanan atas.
4. Jalankan request secara berurutan:
   - `01. Auth Service dan Token` (Register, Login Pelanggan & Admin, Order Secure 401 & 200)
   - `02. CQRS dan Email` (CRUD Produk, Pelanggan, Order + Notifikasi Email Asynchronous)
   - `03. Pengujian Data Isolation Pelanggan` (Role Pelanggan terisolasi vs Role Admin melihat semua)
   - `04. Infrastruktur dan Monitoring` (Eureka & RabbitMQ)

---

## 3. Penjelasan Teknis Tiap Fase (Untuk Dijelaskan ke Dosen)

### FASE 1: Infrastruktur Microservices
- Tunjukkan dashboard Eureka di browser: `http://localhost:8761`
- **Poin Penjelasan**:
  *"Semua service (`API-GATEWAY`, `AUTH`, `EMAIL`, `ORDER`, `PELANGGAN`, `PRODUK`) terdaftar di Eureka. Semua pemanggilan client hanya melalui API Gateway port 9001."*

### FASE 2: Produk (CQRS Port 8081)
- **POST/PUT/DELETE**: Menulis ke `jdbc:h2:mem:product_write` (tabel: `PRODUK_WRITE`), lalu mempublikasikan event ke antrean `produk-sync-queue`.
- **GET**: Membaca dari `jdbc:h2:mem:product_read` (tabel: `PRODUK_READ`).
- H2 Console: `http://localhost:8081/h2-console`

### FASE 3: Pelanggan (CQRS Port 8082)
- Menambahkan pelanggan baru lengkap dengan field `username`.
- **POST/PUT/DELETE**: Menulis ke `jdbc:h2:mem:pelanggan_write` (tabel: `PELANGGAN_WRITE`), lalu mempublikasikan event ke `pelanggan-sync-queue`.
- **GET**: Membaca dari `jdbc:h2:mem:pelanggan_read` (tabel: `PELANGGAN_READ`).
- H2 Console: `http://localhost:8082/h2-console`

### FASE 4: Transaksi Order Publik & Notifikasi Email
- Buat order melalui `POST /api/order`.
- **Poin Penting untuk Ditunjukkan**:
  1. Client hanya mengirim: `produkId`, `pelangganId`, `jumlah`, dan `tanggalTransaksi`. **Client TIDAK mengirim total harga.**
  2. Service Order menghubungi Service Produk via Eureka untuk mengambil harga terkini, lalu menghitung total:
     $$\text{total} = \text{harga} \times \text{jumlah}$$
  3. Service Order otomatis mengirim email konfirmasi ke pelanggan via RabbitMQ queue `order-email-queue`.
  4. Service Order menyinkronkan data order dari `order_write` ke `order_read` via queue `order-sync-queue`.
  5. `GET /api/order/{id}` menggabungkan data Order + Produk + Pelanggan menjadi response detail utuh.

### FASE 5: Pembuktian Pola CQRS (Dual Database)
- Dosen bisa membuktikan pemisahan 2 database terpisah pada browser:
  1. **ORDER** (`http://localhost:8083/h2-console`):
     - `jdbc:h2:mem:order_write` (tabel: `ORDERS_WRITE`)
     - `jdbc:h2:mem:order_read` (tabel: `ORDERS_READ`)
  2. **PRODUK** (`http://localhost:8081/h2-console`):
     - `jdbc:h2:mem:product_write` (tabel: `PRODUK_WRITE`)
     - `jdbc:h2:mem:product_read` (tabel: `PRODUK_READ`)
  3. **PELANGGAN** (`http://localhost:8082/h2-console`):
     - `jdbc:h2:mem:pelanggan_write` (tabel: `PELANGGAN_WRITE`)
     - `jdbc:h2:mem:pelanggan_read` (tabel: `PELANGGAN_READ`)
  *User: `sa`, Password: `password`*
- Dashboard RabbitMQ: `http://localhost:15672` (Queues: `produk-sync-queue`, `pelanggan-sync-queue`, `order-sync-queue`, `order-email-queue`).

### FASE 6: Auth Service & Keamanan (JWT + RBAC + Data Isolation)
1. **Pendaftaran Peran & Login**:
   - `POST /api/auth/register` dengan `role: "Admin"` -> peran Admin.
   - `POST /api/auth/register` dengan `username: "budi_demo"`, `role: "pelanggan"`.
   - Validasi error: Username duplikat (HTTP 400), password salah (HTTP 400).
   - Login berhasil mengembalikan token JWT HS256 dengan masa berlaku 600 detik (`exp: 600`).
2. **Proteksi Endpoint Order Secure (`POST /api/order/secure`)**:
   - Tanpa token: HTTP `401 Unauthorized` ("Akses ditolak: Header 'Authorization: Bearer <token>' wajib disertakan").
   - Dengan token: HTTP `200 OK` (Order berhasil dibuat).
3. **Data Isolation (Privasi Data Pelanggan)**:
   - Login sebagai role **`pelanggan`**: Saat memanggil `GET /api/pelanggan`, sistem otomatis memfilter sehingga pelanggan **hanya dapat melihat data profilnya sendiri**.
   - Login sebagai role **`Admin`**: Bebas melihat seluruh data pelanggan tanpa pembatasan.
