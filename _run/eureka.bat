@echo off
title EUREKA SERVER
cd /d "%~dp0..\eureka"
echo ==== EUREKA SERVER : http://localhost:8761 ====
call mvnw.cmd spring-boot:run
echo.
echo [EUREKA berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
