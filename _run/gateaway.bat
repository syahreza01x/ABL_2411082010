@echo off
title API GATEWAY
cd /d "%~dp0..\gateaway"
echo ==== GATEWAY : http://localhost:9001 ====
call mvnw.cmd spring-boot:run
echo.
echo [GATEWAY berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
