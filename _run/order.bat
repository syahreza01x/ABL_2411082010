@echo off
title ORDER
cd /d "%~dp0..\order"
echo ==== ORDER : http://localhost:8083 ====
call mvnw.cmd spring-boot:run
echo.
echo [ORDER berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
