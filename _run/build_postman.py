import json
import os

collection = {
    "info": {
        "_postman_id": "a9b1c2d3-e4f5-4a6b-8c7d-0e1f2a3b4c5d",
        "name": "ABL Microservices (ABL_2411082010)",
        "description": "Koleksi Postman Resmi Praktikum ABL Microservices:\n1. Auth Service & Keamanan Token (Register, Login, /api/order/secure)\n2. CQRS & Email (Produk, Pelanggan, Order publik + notifikasi email async)\n3. Data Isolation Pelanggan (Role 'pelanggan' vs Role 'Admin')\n4. Infrastruktur & Monitoring (Eureka & RabbitMQ)",
        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
    },
    "variable": [
        {"key": "baseUrl", "value": "http://localhost:9001", "type": "string"},
        {"key": "orderId", "value": "1", "type": "string"},
        {"key": "produkId", "value": "1", "type": "string"},
        {"key": "pelangganId", "value": "1", "type": "string"},
        {"key": "token", "value": "", "type": "string"},
        {"key": "adminToken", "value": "", "type": "string"}
    ],
    "item": [
        # FOLDER 1: AUTH SERVICE
        {
            "name": "01. Auth Service dan Token",
            "item": [
                {
                    "name": "01. Register User Admin",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "admin_demo", "password": "password123", "role": "Admin"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "02. Register User Pelanggan",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "budi_demo", "password": "123", "role": "pelanggan"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "03. Register Username Duplikat (Harus 400)",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "admin_demo", "password": "password123", "role": "Admin"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "04. Login Password Salah (Harus 400)",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "budi_demo", "password": "password_salah"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "05. Login Pelanggan Berhasil (Simpan Token Pelanggan) ⭐",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "var json = pm.response.json();",
                                "pm.test('Mendapatkan Token JWT', function () {",
                                "    pm.expect(json).to.have.property('token');",
                                "    pm.expect(json.expiresIn).to.eql(600);",
                                "});",
                                "if (json && json.token) {",
                                "    pm.collectionVariables.set('token', json.token);",
                                "    pm.environment.set('token', json.token);",
                                "    console.log('Token JWT Pelanggan disimpan: ' + json.token);",
                                "}"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "budi_demo", "password": "123"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "06. Login Admin Berhasil (Simpan Token Admin) ⭐",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "var json = pm.response.json();",
                                "if (json && json.token) {",
                                "    pm.collectionVariables.set('adminToken', json.token);",
                                "    pm.environment.set('adminToken', json.token);",
                                "    console.log('Token JWT Admin disimpan: ' + json.token);",
                                "}"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"username": "admin_demo", "password": "password123"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "07. Order Secure Tanpa Token (Harus 401 Unauthorized) ⚠️",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});",
                                "var json = pm.response.json();",
                                "pm.test('Pesan error ditolak karena tidak ada token', function () {",
                                "    pm.expect(json.error).to.include('Akses ditolak');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"produkId": 1, "pelangganId": 1, "jumlah": 2, "tanggalTransaksi": "2026-10-30"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/order/secure", "host": ["{{baseUrl}}"], "path": ["api", "order", "secure"]}
                    }
                },
                {
                    "name": "08. Order Secure Dengan Token (Berhasil 200 OK) ⭐",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "var json = pm.response.json();",
                                "pm.test('Order berhasil dibuat dengan token', function () {",
                                "    pm.expect(json).to.have.property('id');",
                                "    pm.expect(json).to.have.property('total');",
                                "});",
                                "if (json && json.id) {",
                                "    pm.collectionVariables.set('orderId', json.id);",
                                "    pm.environment.set('orderId', json.id);",
                                "}"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Content-Type", "value": "application/json"},
                            {"key": "Authorization", "value": "Bearer {{token}}"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": json.dumps({"produkId": 1, "pelangganId": 1, "jumlah": 2, "tanggalTransaksi": "2026-10-30"}, indent=2)
                        },
                        "url": {"raw": "{{baseUrl}}/api/order/secure", "host": ["{{baseUrl}}"], "path": ["api", "order", "secure"]}
                    }
                }
            ]
        },

        # FOLDER 2: CQRS DAN EMAIL
        {
            "name": "02. CQRS dan Email",
            "item": [
                # Sub 1: CQRS Produk
                {
                    "name": "CQRS Produk",
                    "item": [
                        {
                            "name": "01. Tambah Produk (Write DB -> Sync)",
                            "event": [{
                                "listen": "test",
                                "script": {
                                    "exec": [
                                        "var json = pm.response.json();",
                                        "if (json && json.id) { pm.collectionVariables.set('produkId', json.id); pm.environment.set('produkId', json.id); }"
                                    ],
                                    "type": "text/javascript"
                                }
                            }],
                            "request": {
                                "method": "POST",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"nama": "Kopi Susu Gula Aren", "jenis": "Minuman", "harga": 15000, "deskripsi": "Kopi susu espresso gula aren"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/produk", "host": ["{{baseUrl}}"], "path": ["api", "produk"]}
                            }
                        },
                        {
                            "name": "02. Get Semua Produk (Read DB)",
                            "request": {
                                "method": "GET",
                                "url": {"raw": "{{baseUrl}}/api/produk", "host": ["{{baseUrl}}"], "path": ["api", "produk"]}
                            }
                        },
                        {
                            "name": "03. Get Produk Berdasarkan ID",
                            "request": {
                                "method": "GET",
                                "url": {"raw": "{{baseUrl}}/api/produk/{{produkId}}", "host": ["{{baseUrl}}"], "path": ["api", "produk", "{{produkId}}"]}
                            }
                        },
                        {
                            "name": "04. Update Produk",
                            "request": {
                                "method": "PUT",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"nama": "Kopi Susu Premium", "jenis": "Minuman", "harga": 18000, "deskripsi": "Versi double shot"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/produk/{{produkId}}", "host": ["{{baseUrl}}"], "path": ["api", "produk", "{{produkId}}"]}
                            }
                        },
                        {
                            "name": "05. Hapus Produk",
                            "request": {
                                "method": "DELETE",
                                "url": {"raw": "{{baseUrl}}/api/produk/{{produkId}}", "host": ["{{baseUrl}}"], "path": ["api", "produk", "{{produkId}}"]}
                            }
                        }
                    ]
                },

                # Sub 2: CQRS Pelanggan
                {
                    "name": "CQRS Pelanggan",
                    "item": [
                        {
                            "name": "01. Tambah Pelanggan (Write DB -> Sync)",
                            "event": [{
                                "listen": "test",
                                "script": {
                                    "exec": [
                                        "var json = pm.response.json();",
                                        "if (json && json.id) { pm.collectionVariables.set('pelangganId', json.id); pm.environment.set('pelangganId', json.id); }"
                                    ],
                                    "type": "text/javascript"
                                }
                            }],
                            "request": {
                                "method": "POST",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"username": "budi_demo", "nama": "Budi Santoso", "jenis_kelamin": "L", "alamat": "Padang", "email": "alicansid9@gmail.com"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/pelanggan", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan"]}
                            }
                        },
                        {
                            "name": "02. Get Pelanggan Berdasarkan ID (Internal)",
                            "request": {
                                "method": "GET",
                                "url": {"raw": "{{baseUrl}}/api/pelanggan/{{pelangganId}}", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan", "{{pelangganId}}"]}
                            }
                        },
                        {
                            "name": "03. Update Pelanggan",
                            "request": {
                                "method": "PUT",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"username": "budi_demo", "nama": "Budi Santoso", "jenis_kelamin": "L", "alamat": "Padang Barat", "email": "alicansid9@gmail.com"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/pelanggan/{{pelangganId}}", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan", "{{pelangganId}}"]}
                            }
                        },
                        {
                            "name": "04. Hapus Pelanggan",
                            "request": {
                                "method": "DELETE",
                                "url": {"raw": "{{baseUrl}}/api/pelanggan/{{pelangganId}}", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan", "{{pelangganId}}"]}
                            }
                        }
                    ]
                },

                # Sub 3: CQRS Order dan Email
                {
                    "name": "CQRS Order dan Email",
                    "item": [
                        {
                            "name": "01. Tambah Order Publik (Kalkulasi Server + Email Notifikasi) ⭐",
                            "event": [{
                                "listen": "test",
                                "script": {
                                    "exec": [
                                        "pm.test('Status code is 200 OK', function () {",
                                        "    pm.response.to.have.status(200);",
                                        "});",
                                        "var json = pm.response.json();",
                                        "pm.test('Total berhasil dihitung server', function () {",
                                        "    pm.expect(json).to.have.property('total');",
                                        "    pm.expect(json.total).to.be.above(0);",
                                        "});",
                                        "if (json && json.id) {",
                                        "    pm.collectionVariables.set('orderId', json.id);",
                                        "    pm.environment.set('orderId', json.id);",
                                        "}"
                                    ],
                                    "type": "text/javascript"
                                }
                            }],
                            "request": {
                                "method": "POST",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"produkId": 1, "pelangganId": 1, "jumlah": 3, "tanggalTransaksi": "2026-10-30"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/order", "host": ["{{baseUrl}}"], "path": ["api", "order"]}
                            }
                        },
                        {
                            "name": "02. Get Semua Order (Read DB)",
                            "request": {
                                "method": "GET",
                                "url": {"raw": "{{baseUrl}}/api/order", "host": ["{{baseUrl}}"], "path": ["api", "order"]}
                            }
                        },
                        {
                            "name": "03. Get Detail Order Berdasarkan ID (Join Produk & Pelanggan) ⭐",
                            "request": {
                                "method": "GET",
                                "url": {"raw": "{{baseUrl}}/api/order/{{orderId}}", "host": ["{{baseUrl}}"], "path": ["api", "order", "{{orderId}}"]}
                            }
                        },
                        {
                            "name": "04. Update Order",
                            "request": {
                                "method": "PUT",
                                "header": [{"key": "Content-Type", "value": "application/json"}],
                                "body": {
                                    "mode": "raw",
                                    "raw": json.dumps({"produkId": 1, "pelangganId": 1, "jumlah": 5, "tanggalTransaksi": "2026-10-30"}, indent=2)
                                },
                                "url": {"raw": "{{baseUrl}}/api/order/{{orderId}}", "host": ["{{baseUrl}}"], "path": ["api", "order", "{{orderId}}"]}
                            }
                        },
                        {
                            "name": "05. Hapus Order",
                            "request": {
                                "method": "DELETE",
                                "url": {"raw": "{{baseUrl}}/api/order/{{orderId}}", "host": ["{{baseUrl}}"], "path": ["api", "order", "{{orderId}}"]}
                            }
                        }
                    ]
                }
            ]
        },

        # FOLDER 3: DATA ISOLATION (RBAC PELANGGAN)
        {
            "name": "03. Pengujian Data Isolation Pelanggan",
            "item": [
                {
                    "name": "01. Get Semua Pelanggan Tanpa Token (Harus 401 Unauthorized) ⚠️",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "url": {"raw": "{{baseUrl}}/api/pelanggan", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan"]}
                    }
                },
                {
                    "name": "02. Get Pelanggan dengan Role 'pelanggan' (Hanya Data Sendiri) ⭐",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "var list = pm.response.json();",
                                "pm.test('Hanya berisi data milik pengguna login', function () {",
                                "    pm.expect(list).to.be.an('array');",
                                "    list.forEach(function(item) {",
                                "        pm.expect(item.username === 'budi_demo' || item.nama === 'Budi Santoso').to.be.true;",
                                "    });",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{token}}"}
                        ],
                        "url": {"raw": "{{baseUrl}}/api/pelanggan", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan"]}
                    }
                },
                {
                    "name": "03. Get Pelanggan dengan Role 'Admin' (Bebas Melihat Semua) ⭐",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "var list = pm.response.json();",
                                "pm.test('Admin melihat seluruh pelanggan', function () {",
                                "    pm.expect(list).to.be.an('array');",
                                "    pm.expect(list.length).to.be.above(0);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{adminToken}}"}
                        ],
                        "url": {"raw": "{{baseUrl}}/api/pelanggan", "host": ["{{baseUrl}}"], "path": ["api", "pelanggan"]}
                    }
                }
            ]
        },

        # FOLDER 4: MONITORING
        {
            "name": "04. Infrastruktur dan Monitoring",
            "item": [
                {
                    "name": "01. Cek Eureka Services (Dashboard JSON)",
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Accept", "value": "application/json"}],
                        "url": {"raw": "http://localhost:8761/eureka/apps", "protocol": "http", "host": ["localhost"], "port": "8761", "path": ["eureka", "apps"]}
                    }
                },
                {
                    "name": "02. Cek RabbitMQ Queues Status",
                    "request": {
                        "method": "GET",
                        "header": [
                            {"key": "Authorization", "value": "Basic Z3Vlc3Q6Z3Vlc3Q="}
                        ],
                        "url": {"raw": "http://localhost:15672/api/queues", "protocol": "http", "host": ["localhost"], "port": "15672", "path": ["api", "queues"]}
                    }
                }
            ]
        }
    ]
}

script_dir = os.path.dirname(os.path.abspath(__file__))
postman_dir = os.path.join(script_dir, "postman")
os.makedirs(postman_dir, exist_ok=True)

col_path = os.path.join(postman_dir, "ABL_CQRS.postman_collection.json")
with open(col_path, "w", encoding="utf-8") as f:
    json.dump(collection, f, indent=2, ensure_ascii=False)

env = {
    "id": "e1f2a3b4-c5d6-7e8f-9a0b-1c2d3e4f5a6b",
    "name": "ABL CQRS (Local)",
    "values": [
        {"key": "baseUrl", "value": "http://localhost:9001", "enabled": True},
        {"key": "orderId", "value": "1", "enabled": True},
        {"key": "produkId", "value": "1", "enabled": True},
        {"key": "pelangganId", "value": "1", "enabled": True},
        {"key": "token", "value": "", "enabled": True},
        {"key": "adminToken", "value": "", "enabled": True}
    ],
    "_postman_variable_scope": "environment"
}

env_path = os.path.join(postman_dir, "ABL_CQRS.postman_environment.json")
with open(env_path, "w", encoding="utf-8") as f:
    json.dump(env, f, indent=2, ensure_ascii=False)

print("Collection & Environment updated successfully at: " + col_path)
