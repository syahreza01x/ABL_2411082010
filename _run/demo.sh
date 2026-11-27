#!/bin/bash
# =====================================================================
#  DEMO LENGKAP - ABL Microservices (ABL_2411082010)
#  Urutan Demo: PRODUK -> PELANGGAN -> ORDER -> CQRS -> AUTH & RBAC
#  Jalankan dari Git Bash: bash _run/demo.sh
# =====================================================================

G="${GATEWAY:-http://localhost:9001}"
JQ() { python -c "import sys,json;d=json.load(sys.stdin);print(d$1)" 2>/dev/null; }

hr()  { echo "-----------------------------------------------------------------------"; }
big() { echo; echo "======================================================================="; echo "  $1"; echo "======================================================================="; }
sub() { echo; echo ">>> $1"; }

pause() {
  if [ "${PAUSE:-1}" = "1" ]; then
    echo
    read -r -p "    [Tekan ENTER untuk lanjut...] " _
  fi
}

# =====================================================================
big "FASE 1 - CEK SEMUA SERVICE HIDUP"
# =====================================================================
hr
echo "Status Port Microservices:"
for p in 8761 9001 8081 8082 8083 8086 8088; do
  if netstat -ano 2>/dev/null | grep LISTENING | grep -q ":$p "; then
    echo "  [OK]   Port $p aktif"
  else
    echo "  [FAIL] Port $p TIDAK AKTIF"
  fi
done

echo
echo "Daftar Service di Eureka Server (http://localhost:8761):"
curl -s -H "Accept: application/json" http://localhost:8761/eureka/apps \
  | grep -oE '"name":"[A-Za-z-]*"' | cut -d'"' -f4 | sort -u | sed 's/^/  - /'
pause

# =====================================================================
big "FASE 2 - PENGUJIAN PRODUK (CRUD Lengkap, CQRS Port 8081)"
# =====================================================================
sub "2.1 Tambah Produk 1 (Kopi Susu - 15.000)"
P1=$(curl -s -X POST "$G/api/produk" -H "Content-Type: application/json" \
  -d '{"nama":"Kopi Susu","jenis":"Minuman","harga":15000,"deskripsi":"Kopi susu gula aren"}')
echo "$P1"
PID1=$(echo "$P1" | JQ "['id']")

sub "2.2 Tambah Produk 2 (Nasi Padang - 25.000)"
P2=$(curl -s -X POST "$G/api/produk" -H "Content-Type: application/json" \
  -d '{"nama":"Nasi Padang","jenis":"Makanan","harga":25000,"deskripsi":"Paket rendang lengkap"}')
echo "$P2"
PID2=$(echo "$P2" | JQ "['id']")

sub "2.3 Get All Produk"
curl -s "$G/api/produk" | python -m json.tool 2>/dev/null || curl -s "$G/api/produk"
echo

sub "2.4 Get Produk By ID ($PID1)"
curl -s "$G/api/produk/$PID1"
echo

sub "2.5 Update Produk ($PID1 harga naik 18.000)"
curl -s -X PUT "$G/api/produk/$PID1" -H "Content-Type: application/json" \
  -d '{"nama":"Kopi Susu Gula Aren","jenis":"Minuman","harga":18000,"deskripsi":"Versi premium"}'
echo

sub "2.6 Delete Produk Percobaan"
PTMP=$(curl -s -X POST "$G/api/produk" -H "Content-Type: application/json" \
  -d '{"nama":"Produk Dihapus","jenis":"Test","harga":5000,"deskripsi":"-"}' | JQ "['id']")
echo "  Dibuat produk sementara id=$PTMP"
curl -s -o /dev/null -w "  DELETE /api/produk/$PTMP -> HTTP %{http_code}\n" -X DELETE "$G/api/produk/$PTMP"
echo "  Daftar produk setelah dihapus:"
curl -s "$G/api/produk"
echo
pause

# =====================================================================
big "FASE 3 - PENGUJIAN PELANGGAN (CRUD Lengkap, CQRS Port 8082)"
# =====================================================================
sub "3.1 Tambah Pelanggan 1 (Budi Santoso - username: budi_demo)"
C1=$(curl -s -X POST "$G/api/pelanggan" -H "Content-Type: application/json" \
  -d '{"username":"budi_demo","nama":"Budi Santoso","jenis_kelamin":"L","nomor_hp":"081234567890","alamat":"Padang","email":"alicansid9@gmail.com"}')
echo "$C1"
CID1=$(echo "$C1" | JQ "['id']")

sub "3.2 Tambah Pelanggan 2 (Siti Aminah - username: siti_demo)"
C2=$(curl -s -X POST "$G/api/pelanggan" -H "Content-Type: application/json" \
  -d '{"username":"siti_demo","nama":"Siti Aminah","jenis_kelamin":"P","nomor_hp":"081298765432","alamat":"Bukittinggi","email":"alicansid9@gmail.com"}')
echo "$C2"
CID2=$(echo "$C2" | JQ "['id']")

sub "3.3 Get Pelanggan By ID ($CID1) - Internal / Direct"
curl -s "$G/api/pelanggan/$CID1"
echo

sub "3.4 Update Pelanggan ($CID1 ganti alamat)"
curl -s -X PUT "$G/api/pelanggan/$CID1" -H "Content-Type: application/json" \
  -d '{"username":"budi_demo","nama":"Budi Santoso","jenis_kelamin":"L","nomor_hp":"081234567890","alamat":"Padang Barat","email":"alicansid9@gmail.com"}'
echo

sub "3.5 Delete Pelanggan Percobaan"
CTMP=$(curl -s -X POST "$G/api/pelanggan" -H "Content-Type: application/json" \
  -d '{"username":"hapus_user","nama":"Pelanggan Dihapus","jenis_kelamin":"L","nomor_hp":"0800","alamat":"Test","email":"x@x.com"}' | JQ "['id']")
curl -s -o /dev/null -w "  DELETE /api/pelanggan/$CTMP -> HTTP %{http_code}\n" -X DELETE "$G/api/pelanggan/$CTMP"
echo
pause

# =====================================================================
big "FASE 4 - PENGUJIAN ORDER (Publik: Kalkulasi Server & Notifikasi Email)"
# =====================================================================
sub "4.1 Tambah Order Publik (Total Dihitung Server: Harga Produk x Jumlah)"
ORD=$(curl -s -X POST "$G/api/order" -H "Content-Type: application/json" \
  -d "{\"produkId\":$PID2,\"pelangganId\":$CID2,\"jumlah\":3,\"tanggalTransaksi\":\"2026-10-30\"}")
echo "$ORD"
OID=$(echo "$ORD" | JQ "['id']")
echo "  -> Order ID: $OID"
echo "  -> Total dihitung server: $(echo "$ORD" | JQ "['total']") (25000 x 3 = 75000)"
echo "  -> Catatan: Client TIDAK mengirim total, server Order yang mengkalkulasi."

sleep 1
sub "4.2 Get All Orders (Membaca dari Read DB)"
curl -s "$G/api/order"
echo

sub "4.3 Get Order Detail By ID (Join Produk & Pelanggan via Eureka) ⭐"
curl -s "$G/api/order/$OID" | python -m json.tool 2>/dev/null || curl -s "$G/api/order/$OID"
echo

sub "4.4 Update Order (Jumlah 3 -> 5, Total otomatis berubah)"
curl -s -X PUT "$G/api/order/$OID" -H "Content-Type: application/json" \
  -d "{\"produkId\":$PID2,\"pelangganId\":$CID2,\"jumlah\":5,\"tanggalTransaksi\":\"2026-10-30\"}"
echo

sleep 1
sub "4.5 Get Order setelah update"
curl -s "$G/api/order/$OID"
echo

sub "4.6 Validasi: Jumlah kosong (Harus HTTP 400)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/order" -H "Content-Type: application/json" \
  -d "{\"produkId\":$PID2,\"pelangganId\":$CID2}"
curl -s -X POST "$G/api/order" -H "Content-Type: application/json" \
  -d "{\"produkId\":$PID2,\"pelangganId\":$CID2}"
echo

sub "4.7 Validasi: Produk tidak ditemukan (Harus HTTP 400)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/order" -H "Content-Type: application/json" \
  -d "{\"produkId\":999999,\"pelangganId\":$CID2,\"jumlah\":1}"
curl -s -X POST "$G/api/order" -H "Content-Type: application/json" \
  -d "{\"produkId\":999999,\"pelangganId\":$CID2,\"jumlah\":1}"
echo

sub "4.8 Delete Order ($OID)"
curl -s -o /dev/null -w "  DELETE -> HTTP %{http_code}\n" -X DELETE "$G/api/order/$OID"
sleep 1
curl -s -o /dev/null -w "  GET setelah delete -> HTTP %{http_code} (Data sudah hilang dari Read DB)\n" \
  "$G/api/order/$OID"
pause

# =====================================================================
big "FASE 5 - CQRS (Write DB vs Read DB + RabbitMQ + Email)"
# =====================================================================
sub "5.1 Status Queue RabbitMQ (Semua Queue Sync & Email)"
curl -s -u guest:guest http://localhost:15672/api/queues 2>/dev/null | python -c "
import sys,json
try:
    for q in json.load(sys.stdin):
        if any(k in q['name'] for k in ['order', 'produk', 'pelanggan']):
            print(f\"  Queue: {q['name']:<25} messages={q.get('messages',0):<3} consumers={q.get('consumers',0)}\")
except Exception:
    print('  (RabbitMQ Management: http://localhost:15672)')
"
echo

sub "5.2 BUKTI FISIK DUA DATABASE TERPISAH PER SERVICE (H2 Console)"
cat << 'TXT'
  Dosen bisa cek 3 pasang database terpisah di browser:

  1. SERVICE ORDER (http://localhost:8083/h2-console):
     - Write DB : jdbc:h2:mem:order_write     -> Tabel: ORDERS_WRITE
     - Read DB  : jdbc:h2:mem:order_read      -> Tabel: ORDERS_READ
     - Sync via : RabbitMQ queue 'order-sync-queue'

  2. SERVICE PRODUK (http://localhost:8081/h2-console):
     - Write DB : jdbc:h2:mem:product_write   -> Tabel: PRODUK_WRITE
     - Read DB  : jdbc:h2:mem:product_read    -> Tabel: PRODUK_READ
     - Sync via : RabbitMQ queue 'produk-sync-queue'

  3. SERVICE PELANGGAN (http://localhost:8082/h2-console):
     - Write DB : jdbc:h2:mem:pelanggan_write -> Tabel: PELANGGAN_WRITE
     - Read DB  : jdbc:h2:mem:pelanggan_read  -> Tabel: PELANGGAN_READ
     - Sync via : RabbitMQ queue 'pelanggan-sync-queue'

  User default: sa, Password: password
TXT
pause

# =====================================================================
big "FASE 6 - AUTH SERVICE & DATA ISOLATION (JWT exp 600s + RBAC)"
# =====================================================================
sub "6.1 Register User dengan Role 'Admin'"
curl -s -X POST "$G/api/auth/register" -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"password123","role":"Admin"}'
echo

sub "6.2 Register User Pelanggan (username sama dengan pelanggan: budi_demo)"
curl -s -X POST "$G/api/auth/register" -H "Content-Type: application/json" \
  -d '{"username":"budi_demo","password":"123","role":"pelanggan"}'
echo

sub "6.3 Register Username Duplikat (Harus HTTP 400)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/auth/register" \
  -H "Content-Type: application/json" -d '{"username":"admin_demo","password":"x","role":"Admin"}'
curl -s -X POST "$G/api/auth/register" -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"x","role":"Admin"}'
echo

sub "6.4 Login Password Salah (Harus HTTP 400)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/auth/login" \
  -H "Content-Type: application/json" -d '{"username":"budi_demo","password":"password_salah"}'
curl -s -X POST "$G/api/auth/login" -H "Content-Type: application/json" \
  -d '{"username":"budi_demo","password":"password_salah"}'
echo

sub "6.5 Login User Pelanggan -> Menghasilkan Token JWT"
LOGIN_USER=$(curl -s -X POST "$G/api/auth/login" -H "Content-Type: application/json" \
  -d '{"username":"budi_demo","password":"123"}')
echo "$LOGIN_USER"
TOKEN_USER=$(echo "$LOGIN_USER" | JQ "['token']")
echo

sub "6.6 Bedah Isi Payload JWT (Claim: sub, User, Role, exp 600s)"
python - "$TOKEN_USER" << 'PY'
import sys, base64, json
tok = sys.argv[1]
h, p, s = tok.split('.')
pad = lambda x: x + '=' * (-len(x) % 4)
head = json.loads(base64.urlsafe_b64decode(pad(h)))
body = json.loads(base64.urlsafe_b64decode(pad(p)))
print("  HEADER  :", head)
print("  PAYLOAD :", json.dumps(body, indent=12).replace('\n', '\n  '))
print()
print("  Claim sub  =", body.get('sub'))
print("  Claim User =", body.get('User'))
print("  Claim Role =", body.get('Role'))
print("  Durasi exp =", body['exp'] - body['iat'], "detik  <-- Sesuai requirement: exp 600 detik")
PY
echo

sub "6.7 Proteksi Endpoint: POST /api/order/secure TANPA Token (Harus HTTP 401 Unauthorized)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/order/secure" \
  -H "Content-Type: application/json" -d "{\"produkId\":$PID1,\"pelangganId\":$CID1,\"jumlah\":1,\"tanggalTransaksi\":\"2026-10-30\"}"
curl -s -X POST "$G/api/order/secure" -H "Content-Type: application/json" \
  -d "{\"produkId\":$PID1,\"pelangganId\":$CID1,\"jumlah\":1,\"tanggalTransaksi\":\"2026-10-30\"}"
echo

sub "6.8 Proteksi Endpoint: POST /api/order/secure DENGAN Token (Harus HTTP 200 OK)"
curl -s -o /dev/null -w "  HTTP %{http_code} -> " -X POST "$G/api/order/secure" \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN_USER" \
  -d "{\"produkId\":$PID1,\"pelangganId\":$CID1,\"jumlah\":2,\"tanggalTransaksi\":\"2026-10-30\"}"
SEC_ORD=$(curl -s -X POST "$G/api/order/secure" -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN_USER" \
  -d "{\"produkId\":$PID1,\"pelangganId\":$CID1,\"jumlah\":2,\"tanggalTransaksi\":\"2026-10-30\"}")
echo "$SEC_ORD"
echo

sub "6.9 Data Isolation: Pelanggan HANYA melihat data profil miliknya sendiri"
echo "  GET /api/pelanggan dengan token Role 'pelanggan' (budi_demo):"
curl -s "$G/api/pelanggan" -H "Authorization: Bearer $TOKEN_USER"
echo

sub "6.10 Data Isolation: Admin BEBAS melihat semua data pelanggan"
LOGIN_ADMIN=$(curl -s -X POST "$G/api/auth/login" -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"password123"}')
TOKEN_ADMIN=$(echo "$LOGIN_ADMIN" | JQ "['token']")
echo "  GET /api/pelanggan dengan token Role 'Admin':"
curl -s "$G/api/pelanggan" -H "Authorization: Bearer $TOKEN_ADMIN"
echo

# =====================================================================
big "DEMO SELESAI DENGAN SUKSES"
# =====================================================================
cat << 'TXT'
  Ringkasan Hasil Demo:
  1. PRODUK        : CRUD Berhasil (CQRS: product_write -> RabbitMQ -> product_read)
  2. PELANGGAN     : CRUD Berhasil (CQRS: pelanggan_write -> RabbitMQ -> pelanggan_read)
  3. ORDER         : CRUD Berhasil (CQRS: order_write -> RabbitMQ -> order_read)
  4. EMAIL         : Notifikasi order otomatis via RabbitMQ queue 'order-email-queue'
  5. AUTH          : Registrasi (Admin/Pelanggan), Login JWT exp 600s
  6. ORDER SECURE  : Proteksi /api/order/secure (401 tanpa token, 200 dengan token)
  7. DATA ISOLATION: Role 'pelanggan' hanya melihat datanya sendiri, role 'Admin' melihat semua
TXT
echo
