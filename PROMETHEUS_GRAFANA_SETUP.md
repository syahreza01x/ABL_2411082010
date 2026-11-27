# Panduan Setup Monitoring Prometheus & Grafana (Spring Boot + Eureka)

Dokumen ini merangkum langkah-langkah yang sudah dilakukan untuk memasang monitoring **Prometheus** dan **Grafana** pada seluruh microservice (`product`, `gateaway`, `pelanggan`, `auth`, `email`, dan `order`) menggunakan **Eureka Service Discovery** (`eureka_sd_configs`).

> **Catatan Arsitektur:**
> Di setup ini, microservice (`eureka`, `product`, dll.) berjalan langsung di **Windows / host**, sedangkan **Prometheus** dan **Grafana** berjalan di dalam **Docker**. Karena itu digunakan `host.docker.internal` agar container Prometheus bisa mengakses Eureka (`8761`) dan service `product` (`8081`) yang ada di host.

---

## Ringkasan File yang Diubah / Ditambahkan

1. `pom.xml` di masing-masing service (`product`, `gateaway`, `pelanggan`, `auth`, `email`, `order`) — menambahkan dependency Actuator & Micrometer Prometheus.
2. `application.properties` (`product`, `pelanggan`, `auth`, `email`, `order`) dan `gateaway/src/main/resources/application.yaml` — mengaktifkan endpoint `/actuator/prometheus` dan `/actuator/health`.
3. `prometheus/prometheus.yml` — konfigurasi Prometheus untuk membaca target dari Eureka.
4. `docker-compose.yml` — menjalankan container Prometheus (`9090`) dan Grafana (`3000`).

---

## Langkah 1: Tambah Dependency di `product/pom.xml`

Buka `product/pom.xml`, lalu tambahkan 2 dependency berikut di dalam `<dependencies>`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

---

## Langkah 2: Aktifkan Endpoint di Konfigurasi Masing-masing Service

Untuk `product`, `pelanggan`, `auth`, `email`, dan `order`, tambahkan di `src/main/resources/application.properties`:

```properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.prometheus.enabled=true
management.endpoint.health.enabled=true
management.health.show-details=always
management.metrics.export.prometheus.enabled=true
```

Khusus untuk `gateaway` yang memakai YAML (`gateaway/src/main/resources/application.yaml`), tambahkan format YAML-nya:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    prometheus:
      enabled: true
    health:
      enabled: true
  health:
    show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
```

> **Verifikasi cepat:** Setelah service dijalankan ulang, cek di browser:
> - `http://localhost:8081/actuator/health` → status harus `UP`
> - `http://localhost:8081/actuator/prometheus` → muncul teks metrik JVM/HTTP
> *(Ganti port sesuai service: `9001` gateaway, `8082` pelanggan, `8088` auth, `8086` email, `8083` order.)*

---

## Langkah 3: Buat File `prometheus/prometheus.yml`

Buat folder `prometheus` di root project, lalu buat file `prometheus/prometheus.yml`:

```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: 'eureka-microservices'
    eureka_sd_configs:
      - server: 'http://host.docker.internal:8761/eureka'
    relabel_configs:
      # Ubah 127.0.0.1:<port> dari Eureka agar bisa diakses dari dalam container Docker
      - source_labels: [__address__]
        regex: '127\.0\.0\.1:(\d+)'
        target_label: __address__
        replacement: 'host.docker.internal:$1'
      # Mengarahkan Prometheus ke endpoint /actuator/prometheus milik Spring Boot
      - target_label: __metrics_path__
        replacement: /actuator/prometheus
      # Menggunakan nama aplikasi dari Eureka sebagai label 'job'
      - source_labels: [__meta_eureka_app_name]
        target_label: job
```

**Kenapa ada rule `127\.0\.0\.1:(\d+)` → `host.docker.internal:$1`?**
Karena di `application.properties` microservice terdaftar ke Eureka sebagai `127.0.0.1:8081`. Jika Prometheus di dalam Docker memanggil `127.0.0.1`, ia akan memanggil dirinya sendiri. Rule ini otomatis membelokkan alamat ke host Windows.

---

## Langkah 4: Buat File `docker-compose.yml`

Buat file `docker-compose.yml` di root project:

```yaml
services:
  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    volumes:
      - ./prometheus:/etc/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
    ports:
      - "9090:9090"
    extra_hosts:
      - "host.docker.internal:host-gateway"

  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
    depends_on:
      - prometheus
```

---

## Langkah 5: Menjalankan Semua Service

1. Pastikan **Eureka Server** (`8761`) dan **`product`** (`8081`) sudah berjalan.
   - Jika `product` sebelumnya sudah berjalan sebelum diedit, **restart** `product` agar dependency dan konfigurasi barunya aktif:
     ```powershell
     cd product
     .\mvnw.cmd spring-boot:run
     ```
2. Jalankan Prometheus & Grafana lewat Docker Compose dari root project:
   ```powershell
   docker compose up -d
   ```

---

## Langkah 6: Verifikasi di Prometheus & Grafana

### 1. Cek Prometheus (`http://localhost:9090`)
- Buka `http://localhost:9090/targets` → pastikan ke-6 target (`PRODUK`, `API-GATEWAY`, `PELANGGAN`, `AUTH`, `EMAIL`, `ORDER`) semuanya berstatus **`UP`**.
- Buka `http://localhost:9090/query`, ketik `up` lalu klik **Execute** → nilai `up` untuk semua job harus **`1`**.

### 2. Hubungkan Grafana (`http://localhost:3000`)
1. Login dengan:
   - **Username:** `admin`
   - **Password:** `admin`
2. Masuk ke **Connections → Data sources → Add data source → Prometheus**.
3. Pada **Prometheus server URL**, isi:
   ```text
   http://prometheus:9090
   ```
4. Klik **Save & test** sampai muncul pesan sukses.
5. Untuk melihat grafik di **Explore**:
   - Pilih data source `prometheus`.
   - Klik tombol **`Code`** di kanan atas kotak query `A`, lalu coba salah satu query:
     - `up{job="PRODUK"}` (status service: `1` = UP, `0` = DOWN)
     - `jvm_memory_used_bytes{job="PRODUK"}` (penggunaan memori JVM)
     - `http_server_requests_seconds_count{job="PRODUK"}` (jumlah request HTTP)
   - Klik **`Run query`** (`Shift + Enter`).
6. *(Opsional)* Untuk dashboard siap pakai, masuk ke **Dashboards → New → Import**, lalu masukkan ID **`4701`** atau **`19004`** (membutuhkan koneksi internet).
