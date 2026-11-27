# PENJELASAN LENGKAP ARSITEKTUR MICROSERVICES ABL (ABL_2411082010)
**Pola CQRS (Dual Database), Autentikasi JWT (Auth Service), Data Isolation (RBAC), dan Notifikasi Asynchronous RabbitMQ**

---

## 1. Peta Layanan & Alur Data

Sistem terdiri dari **7 microservices** dan **1 message broker (RabbitMQ)**:

```
[ CLIENT / POSTMAN ]
         │
         ▼ (Port 9001)
 ┌───────────────┐
 │  API GATEWAY  │ ◄─────── Terdaftar di EUREKA SERVER (Port 8761)
 └───────┬───────┘
         │
         ├──────────────────────┬──────────────────────┬──────────────────────┐
         ▼                      ▼                      ▼                      ▼
  ┌──────────────┐       ┌──────────────┐       ┌──────────────┐       ┌──────────────┐
  │ AUTH SERVICE │       │ PRODUK (CQRS)│       │PELANGGAN(CQRS│       │ ORDER (CQRS) │
  │ (Port 8088)  │       │ (Port 8081)  │       │ (Port 8082)  │       │ (Port 8083)  │
  └──────────────┘       └──────┬───────┘       └──────┬───────┘       └──────┬───────┘
                                │                      │                      │
                                └──────────────┬───────┴──────────────────────┤
                                               ▼                              ▼
                                     ┌──────────────────┐           ┌──────────────────┐
                                     │ RABBITMQ BROKER  │           │  EMAIL SERVICE   │
                                     │  (Port 5672)     │ ────────► │   (Port 8086)    │
                                     └──────────────────┘           └──────────────────┘
```

---

## 2. Penjelasan Lengkap AUTH SERVICE (Registrasi, Login & JWT)

### A. Alur Registrasi Akun Baru
1. **Endpoint**: `POST http://localhost:9001/api/auth/register`
2. **Kodingan Penerima**: `AuthController.java` & `AuthService.java`
   ```java
   // auth/src/main/java/com/reza/auth/controller/AuthController.java
   @PostMapping("/register")
   public ResponseEntity<?> register(@RequestBody User user) {
       User created = authService.register(user);
       return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
               "id", created.getId(),
               "username", created.getUsername(),
               "role", created.getRole(),
               "message", "Registrasi berhasil"
       ));
   }
   ```
3. **Proses**:
   - Jika field `role` kosong, default diberi role `"pelanggan"`.
   - Cek apakah username sudah ada (`userRepository.existsByUsername`). Jika ada, kembalikan HTTP `400 Bad Request`.
   - Simpan entitas `User` ke database `jdbc:h2:mem:auth` tabel `USERS`.

---

### B. Alur Login & Penerbitan Token JWT
1. **Endpoint**: `POST http://localhost:9001/api/auth/login`
2. **Kodingan Pembuat Token (Pengirim)**: `JwtUtil.java`
   ```java
   // auth/src/main/java/com/reza/auth/util/JwtUtil.java
   public String generateToken(String username, String role) {
       long now = System.currentTimeMillis();
       return Jwts.builder()
               .setSubject(username)
               .claim("User", username)
               .claim("Role", role)
               .setIssuedAt(new Date(now))
               .setExpiration(new Date(now + 600 * 1000)) // exp: 600 detik (10 menit)
               .signWith(key, SignatureAlgorithm.HS256)
               .compact();
   }
   ```
3. **Hasil JSON Response ke Client**:
   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIs...",
     "type": "Bearer",
     "expiresIn": 600
   }
   ```

---

### C. Alur Validasi Token pada Service Order (`/secure`)
Client menggunakan token tersebut saat memanggil endpoint secure:
- **Header**: `Authorization: Bearer <token>`
- **Endpoint**: `POST http://localhost:9001/api/order/secure`

#### Kodingan Pemeriksa Token: `JwtInterceptor.java`
```java
// order/src/main/java/com/reza/example/order/config/JwtInterceptor.java
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // HTTP 401
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Akses ditolak: Header 'Authorization: Bearer <token>' wajib disertakan\"}");
            return false;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtUtil.getClaims(token);
            request.setAttribute("User", claims.get("User"));
            request.setAttribute("Role", claims.get("Role"));
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Akses ditolak: Token tidak valid atau sudah kedaluwarsa (exp 600s)\"}");
            return false;
        }
    }
}
```

#### Konfigurasi Pembeda Endpoint Public vs Protected: `WebConfig.java`
```java
// order/src/main/java/com/reza/example/order/config/WebConfig.java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // HANYA /api/order/secure yang diproteksi token JWT
        // Endpoint /api/order/** (publik) tetap bebas token agar pengujian email lancar
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/order/secure");
    }
}
```

---

## 3. Penjelasan Data Isolation & RBAC pada Service Pelanggan

Pelanggan dan Admin memiliki hak akses berbeda terhadap data profil:
1. **Role `pelanggan`**: Hanya boleh melihat data profil milik dirinya sendiri (`username` atau `nama` cocok dengan claim token).
2. **Role `Admin`**: Berhak melihat seluruh daftar pelanggan tanpa batas.

```java
// pelanggan/src/main/java/com/reza/example/pelanggan/query/controller/PelangganQueryController.java
@GetMapping
public ResponseEntity<?> getAllPelanggan(HttpServletRequest request) {
    String role = (String) request.getAttribute("Role");
    String user = (String) request.getAttribute("User");

    if (role == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", "Akses ditolak: Memerlukan token autentikasi (Bearer token). Silakan login terlebih dahulu."
        ));
    }

    // Role 'pelanggan': isolasi data (hanya data sendiri)
    if ("pelanggan".equalsIgnoreCase(role)) {
        List<PelangganRead> ownData = queryService.getAllPelanggan().stream()
                .filter(p -> isOwner(p, user))
                .toList();
        return ResponseEntity.ok(ownData);
    }

    // Role 'Admin': tampilkan semua
    return ResponseEntity.ok(queryService.getAllPelanggan());
}
```

---

## 4. Penjelasan Lengkap Pola CQRS (Dual Database)

CQRS memisahkan operasi Tulis (**Command**) dari operasi Baca (**Query**) ke dalam dua database fisik terpisah dan disinkronkan secara asynchronous melalui RabbitMQ:

```
[ POST / PUT / DELETE ]                [ GET / GET ALL ]
          │                                   │
          ▼                                   ▼
 ┌───────────────────┐              ┌───────────────────┐
 │ CommandController │              │  QueryController  │
 └────────┬──────────┘              └────────┬──────────┘
          │                                   │
          ▼                                   ▼
 ┌───────────────────┐              ┌───────────────────┐
 │  CommandService   │              │   QueryService    │
 └────────┬──────────┘              └────────┬──────────┘
          │                                   │
          ▼                                   ▼
 ┌───────────────────┐              ┌───────────────────┐
 │     WRITE DB      │              │      READ DB      │
 │ (Tabel ..._WRITE) │              │ (Tabel ..._READ)  │
 └────────┬──────────┘              └────────▲──────────┘
          │                                  │
          ▼ rabbitTemplate.convertAndSend    │ readRepository.save()
 ┌───────────────────────────────────────────┴──────────┐
 │                RABBITMQ SYNC QUEUE                   │
 │ (produk-sync-queue / pelanggan-sync-queue / order)   │
 └──────────────────────────────────────────────────────┘
```

### Tabel Rincian Dual Database pada 3 Service

| Service | Komponen | Database URL | Tabel | RabbitMQ Queue Sinkronisasi |
|---|---|---|---|---|
| **PRODUK (:8081)** | Write (Command) | `jdbc:h2:mem:product_write` | `PRODUK_WRITE` | `produk-sync-queue` |
| | Read (Query) | `jdbc:h2:mem:product_read` | `PRODUK_READ` | *(dikonsumsi listener)* |
| **PELANGGAN (:8082)** | Write (Command) | `jdbc:h2:mem:pelanggan_write` | `PELANGGAN_WRITE` | `pelanggan-sync-queue` |
| | Read (Query) | `jdbc:h2:mem:pelanggan_read` | `PELANGGAN_READ` | *(dikonsumsi listener)* |
| **ORDER (:8083)** | Write (Command) | `jdbc:h2:mem:order_write` | `ORDERS_WRITE` | `order-sync-queue` |
| | Read (Query) | `jdbc:h2:mem:order_read` | `ORDERS_READ` | *(dikonsumsi listener)* |

*Kredensial H2: User `sa`, Password `password`*

---

## 5. Penjelasan Notifikasi Email Asynchronous

### A. Pengirim Event Email: Service `order`
Saat transaksi dibuat via `POST /api/order`, order service mengambil detail produk dan pelanggan via Eureka RestTemplate, menghitung total harga ($harga \times jumlah$), lalu mempublikasikan DTO email ke queue `order-email-queue`:
```java
// order/src/main/java/com/reza/example/order/command/service/OrderCommandService.java
private void publishOrderEmail(Order order) {
    Pelanggan pelanggan = getPelanggan(order.getPelangganId());
    Produk produk = getProdukById(order.getProdukId());

    OrderEmailMessage message = new OrderEmailMessage(
            order.getId(),
            pelanggan.getNama(),
            pelanggan.getEmail(),
            produk.getNama(),
            order.getJumlah(),
            order.getTotal(),
            order.getTanggalTransaksi()
    );

    rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EMAIL_QUEUE, message);
}
```

### B. Penerima Event Email: Service `email` (:8086)
Service `email` mendengarkan antrean RabbitMQ `order-email-queue` dan mengirimkan email konfirmasi ke email pelanggan melalui Gmail SMTP:
```java
// email/src/main/java/com/reza/email/service/EmailService.java
@RabbitListener(queues = RabbitMQConfig.ORDER_EMAIL_QUEUE)
public void receiveOrder(OrderEmailMessage message) {
    System.out.println(">>> [EMAIL] Pesan order diterima: " + message);
    // Kirim email konfirmasi via JavaMailSender
    mailSender.send(mail);
}
```

---

## 6. Ringkasan File Eksekusi & Postman

1. **Jalankan Semua Service**:
   - `_run/run_all.bat` (atau jalankan batch per modul di folder `_run/`)
2. **Demo Script Otomatis**:
   - `_run/demo.bat` atau `bash _run/demo.sh`
3. **Import Postman**:
   - Koleksi: `_run/postman/ABL_CQRS.postman_collection.json`
   - Environment: `_run/postman/ABL_CQRS.postman_environment.json`
   - Folder:
     - `01. Auth Service dan Token`
     - `02. CQRS dan Email`
     - `03. Pengujian Data Isolation Pelanggan`
     - `04. Infrastruktur dan Monitoring`
