@echo off
title CONSUMER DEMO
cd /d "%~dp0..\consumer"
echo ==== CONSUMER : http://localhost:8087 ====
call mvnw.cmd spring-boot:run
echo.
echo [CONSUMER berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
