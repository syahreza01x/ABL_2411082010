@echo off
setlocal
title RUN ALL MICROSERVICES
echo =======================================================================
echo   MENJALANKAN SEMUA MICROSERVICES DALAM JENDELA TERPISAH
echo   Urutan: EUREKA -^> BACKEND SERVICES -^> API GATEWAY
echo =======================================================================

echo [0/8] Memastikan Docker RabbitMQ berjalan...
docker start rabbitmq >nul 2>&1
if errorlevel 1 (
    echo Container 'rabbitmq' belum ada, membuat baru...
    docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
)
timeout /t 3 /nobreak >nul

if /i "%~1"=="--logging" (
    echo Menjalankan stack logging produk...
    docker compose -f "%~dp0..\docker-compose.logging.yml" up -d --remove-orphans
    if errorlevel 1 exit /b 1
    echo Kibana: http://localhost:5601
)

echo [1/8] Menjalankan Eureka Server (:8761)...
start "EUREKA (:8761)" cmd /k "cd /d %~dp0..\eureka && call mvnw.cmd spring-boot:run"

echo Menunggu Eureka Server bootstrap (15 detik)...
timeout /t 15 /nobreak >nul

echo [2/8] Menjalankan Produk Service (:8081)...
start "PRODUK (:8081)" cmd /k call "%~dp0produk.bat" %~1

echo [3/8] Menjalankan Pelanggan Service (:8082)...
start "PELANGGAN (:8082)" cmd /k "cd /d %~dp0..\pelanggan && call mvnw.cmd spring-boot:run"

echo [4/8] Menjalankan Order Service (:8083)...
start "ORDER (:8083)" cmd /k "cd /d %~dp0..\order && call mvnw.cmd spring-boot:run"

echo [5/8] Menjalankan Auth Service (:8088)...
start "AUTH (:8088)" cmd /k "cd /d %~dp0..\auth && call mvnw.cmd spring-boot:run"

echo [6/8] Menjalankan Email Service (:8086)...
start "EMAIL (:8086)" cmd /k "cd /d %~dp0..\email && call mvnw.cmd spring-boot:run"

echo Menunggu backend services terdaftar di Eureka (10 detik)...
timeout /t 10 /nobreak >nul

echo [7/8] Menjalankan API Gateway (:9001)...
start "GATEWAY (:9001)" cmd /k "cd /d %~dp0..\gateaway && call mvnw.cmd spring-boot:run"

echo [8/8] Menjalankan RabbitMQ Consumer ^& Producer Demo...
start "CONSUMER (:8087)" cmd /k "cd /d %~dp0..\consumer && call mvnw.cmd spring-boot:run"
start "PRODUCER (:8085)" cmd /k "cd /d %~dp0..\producer && call mvnw.cmd spring-boot:run"

echo.
echo =======================================================================
echo   SEMUA SERVICE SEDANG BERJALAN!
echo   - Eureka Dashboard : http://localhost:8761
echo   - Gateway Route    : http://localhost:9001
echo   - Untuk test demo  : jalankan _run\demo.bat
echo   - Untuk stop semua : jalankan _run\stop_all.bat
echo =======================================================================
pause
