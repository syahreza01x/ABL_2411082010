@echo off
title AUTH
cd /d "%~dp0..\auth"
echo ==== AUTH : http://localhost:8088 ====
call mvnw.cmd spring-boot:run
echo.
echo [AUTH berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
