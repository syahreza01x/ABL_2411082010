@echo off
title PELANGGAN
cd /d "%~dp0..\pelanggan"
echo ==== PELANGGAN : http://localhost:8082 ====
call mvnw.cmd spring-boot:run
echo.
echo [PELANGGAN berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
