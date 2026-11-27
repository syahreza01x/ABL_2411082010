# ABL_2411082010 — Microservices Spring Boot

Project praktikum Arsitektur Microservices: sistem **Produk / Pelanggan / Order** berbasis Spring Boot microservices, dengan **Eureka (Service Discovery)**, **API Gateway**, **Auth Service (JWT)**, **CQRS Pattern** (Write & Read Database terpisah disinkronkan via RabbitMQ), dan **Email Notification Asynchronous** via RabbitMQ.

- Java **21**
- Spring Boot **4.1.1**
- Spring Cloud **2025.1.3**
- Database: **H2 in-memory** (Write & Read Database terpisah pada port masing-masing)
- Message broker: **RabbitMQ** (localhost:5672)

---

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
