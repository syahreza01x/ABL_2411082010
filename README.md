# ABL_2411082010 — Microservices Spring Boot

Project praktikum Arsitektur Microservices: sistem **Produk / Pelanggan / Order** berbasis Spring Boot microservices, dengan **Eureka (Service Discovery)**, **API Gateway**, **Auth Service (JWT)**, **CQRS Pattern** (Write & Read Database terpisah disinkronkan via RabbitMQ), dan **Email Notification Asynchronous** via RabbitMQ.

- Java **21**
- Spring Boot **4.1.1**
- Spring Cloud **2025.1.3**
- Database: **H2 in-memory** (Write & Read Database terpisah pada port masing-masing)
- Message broker: **RabbitMQ** (localhost:5672)

---

## Jenkins CI lokal (Docker)

Dengan Docker Desktop aktif, jalankan `docker compose -f docker-compose.jenkins.yml up -d --build`. Buka <http://127.0.0.1:8090> dan masuk sebagai `admin`. Untuk instalasi baru, baca password awal di terminal lokal dengan `docker compose -f docker-compose.jenkins.yml exec -T jenkins cat /var/jenkins_home/secrets/initialAdminPassword`. Jangan bagikan password ini.

Repo GitHub publik, jadi checkout tidak memerlukan token. Jalankan **Build Now** pada job **ABL-Eureka-CI**. Job checkout branch `main`, menjalankan test Maven, dan menyimpan JAR Eureka. Setelah build pertama, Poll SCM memeriksa perubahan setiap lima menit; tidak perlu webhook atau akses Jenkins dari internet.

Jenkins dibatasi 0,75 CPU, 1 GB RAM, dan satu executor. RabbitMQ, microservices, monitoring, dan logging tidak dibutuhkan untuk build ini. Hentikan hanya Jenkins dengan `docker compose -f docker-compose.jenkins.yml stop`; data tersimpan di volume.

## 1. Arsitektur Microservices

```
                                  ┌──────────────────┐
             Client / Postman ─►  │  API GATEWAY     │  :9001
                                  │  (Spring Cloud)  │
                                  └────────┬─────────┘
                                           │ lb:// (via Eureka)
        ┌───────────────────┬──────────────┴───────┬────────────────────────┐
        ▼                   ▼                      ▼                        ▼
 ┌─────────────┐     ┌─────────────┐     ┌──────────────────────┐    ┌─────────────┐
 │    AUTH     │     │   PRODUK    │     │      PELANGGAN       │    │    ORDER    │
 │    :8088    │     │   :8080     │     │        :8082         │    │    :8083    │
 └─────────────┘     └─────────────┘     └──────────────────────┘    └──────┬──────┘
  (JWT exp 600s)            ▲                      ▲                        │
                            └─────── RestTemplate ─┴────────────────────────┤
                                                                            │
      ┌───────────────────────────────── CQRS Architecture ─────────────────┴────────────────┐
      │                                                                                      │
      │  [COMMAND: POST/PUT/DELETE]                                    [QUERY: GET]          │
      │   OrderCommandController                                        OrderQueryController │
      │          │                                                              ▲            │
      │          ▼                                                              │            │
      │   OrderCommandService                                           OrderQueryService    │
      │          │                                                              ▲            │
      │     ┌────┴────────────┐                                                 │            │
      │     ▼                 ▼                                                 │            │
      │  Write DB        RabbitMQ (Localhost:5672)                              │            │
      │ (order_write)    ├── order-sync-queue ──────► OrderSyncListener ────────┘            │
      │                  │                                (Sinkronisasi Write -> Read DB)    │
      │                  │                                                                   │
      │                  └── order-email-queue ───►  EMAIL Service (:8086) ──► Gmail SMTP    │
      │                                                                                      │
      └──────────────────────────────────────────────────────────────────────────────────────┘

   EUREKA Server :8761  (Service Registry & Discovery)
```

## 2. Daftar Modul & Port

| Modul | Port | Folder | Keterangan |
|---|---|---|---|
| `eureka` | 8761 | `eureka/` | Eureka Server (Registry & Discovery Dashboard di http://localhost:8761) |
| `gateaway` | 9001 | `gateaway/` | Spring Cloud Gateway, routing load-balanced `lb://` |
| `auth` | 8088 | `auth/` | Auth Service: Register & Login dengan JWT (exp 600s) |
| `product` | 8081 | `product/` | Service Produk: CQRS (Write DB `product_write` + Read DB `product_read` disinkronkan via `produk-sync-queue`) |
| `pelanggan` | 8082 | `pelanggan/` | Service Pelanggan: CQRS (Write DB `pelanggan_write` + Read DB `pelanggan_read` disinkronkan via `pelanggan-sync-queue`) |
| `order` | 8083 | `order/` | Service Order: CQRS (Write DB `order_write` + Read DB `order_read`), RestTemplate ke Produk & Pelanggan, auto-calculate total, publish event notifikasi email & sync ke RabbitMQ |
| `email` | 8086 | `email/` | Service Email: Consumer `order-email-queue` → kirim notifikasi order via Gmail SMTP |
| `producer` | 8085 | `producer/` | Demo publish RabbitMQ ke queue `myQueue` |
| `consumer` | 8087 | `consumer/` | Demo listener RabbitMQ dari queue `myQueue` |

---

## 3. Routing API Gateway (:9001)

Semua request dapat dipanggil melalui Gateway di **http://localhost:9001**:

| Gateway Route | Diteruskan ke Service | Service Port |
|---|---|---|
| `/api/auth/**` | `AUTH` | 8088 |
| `/api/produk/**` | `PRODUK` | 8080 |
| `/api/pelanggan/**` | `PELANGGAN` | 8082 |
| `/api/order/**` | `ORDER` | 8083 |

---

## 4. Cara Menjalankan

### Menjalankan Service (Windows)
Buka command prompt terpisah untuk tiap service dari folder `_run/` dengan urutan:

1. `_run\eureka.bat` (tunggu sampai started)
2. `_run\produk.bat`
3. `_run\pelanggan.bat`
4. `_run\order.bat`
5. `_run\gateaway.bat`
6. `_run\auth.bat`
7. `_run\email.bat`
8. `_run\producer.bat` (opsional demo RabbitMQ)
9. `_run\consumer.bat` (opsional demo RabbitMQ)

### Logging Produk dengan Elastic Stack (lokal)

Service produk mengirim log ECS JSON langsung ke RabbitMQ (queue `produk-logs`). Logstash membaca queue itu dan menyimpan log ke Elasticsearch di `product-logs-*`. Tidak ada Filebeat atau file log perantara. Log konsol tetap aktif. Queue logging terpisah dari `produk-sync-queue` yang dipakai CQRS. Log operasi mencakup API lama (`/api/product`) dan CQRS (`/api/produk`).

Stack ini khusus pengembangan lokal. Elasticsearch berjalan tanpa autentikasi; port Elasticsearch dan Kibana hanya dibuka ke loopback. Jangan gunakan konfigurasi ini untuk produksi. Jika Docker Desktop hanya punya sekitar 4 GB RAM, naikkan alokasinya sebelum menjalankan Elastic Stack bersama semua microservices, Prometheus, dan Grafana.

1. Pastikan RabbitMQ tersedia di port `5672`. Untuk mode Docker, jalankan `docker compose up -d rabbitmq`; launcher Maven `_run\run_all.bat --logging` menyalakannya otomatis. Dari root repo, jalankan `docker compose -f docker-compose.logging.yml up -d --remove-orphans` (launcher Maven semua service juga menjalankan langkah ini). Logstash mengakses broker lewat `host.docker.internal:5672` di Docker Desktop. Jika alamat atau kredensial lokal berbeda, set `LOG_RABBITMQ_HOST`, `LOG_RABBITMQ_PORT`, `LOG_RABBITMQ_USER`, `LOG_RABBITMQ_PASSWORD`, dan `LOG_RABBITMQ_VHOST` sesuai koneksi produk.
2. Jika service produk berjalan di Docker, build ulang JAR dan image agar konfigurasi log baru dipakai:
   ```cmd
   pushd product
   mvnw.cmd -DskipTests package
   popd
   docker compose up -d --build produk
   ```
   Untuk mode Maven, jalankan atau mulai ulang produk lewat `_run\produk.bat --logging` jika belum memakai launcher semua service. Profile `rabbit-logging` aktif secara default untuk produk di Docker Compose.
3. Jalankan `curl.exe -fsS http://localhost:8081/api/produk` untuk menghasilkan log. Buka Kibana di http://localhost:5601, buat **Data View** `product-logs-*` dengan `@timestamp` sebagai kolom waktu, lalu buka **Discover**. Filter contoh: `service.name: "produk" and message: "CQRS products listed"`. Index baru muncul setelah log pertama berhasil masuk.
4. Hentikan stack logging dengan `docker compose -f docker-compose.logging.yml down`. Perintah ini tidak menghentikan RabbitMQ. Pesan yang sudah masuk ke queue tetap menunggu selama broker dan datanya dipertahankan; indeks Elasticsearch dan antrean internal Logstash tetap tersimpan di volume Docker.

### Demo Otomatis
Setelah semua service aktif:
```cmd
_run\demo.bat
```
Atau dari Git Bash:
```bash
bash _run/demo.sh
```

---

## 5. Postman Collection

File Postman siap diimpor berada di folder `_run/postman/`:
- Collection: `_run/postman/ABL_CQRS.postman_collection.json`
- Environment: `_run/postman/ABL_CQRS.postman_environment.json`
