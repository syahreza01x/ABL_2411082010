@echo off
setlocal
if /i "%~1"=="--logging" set "SPRING_PROFILES_ACTIVE=rabbit-logging"
title PRODUK
cd /d "%~dp0..\product"
echo ==== PRODUK : http://localhost:8081 ====
call mvnw.cmd spring-boot:run
echo.
echo [PRODUK berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
