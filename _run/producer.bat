@echo off
title PRODUCER DEMO
cd /d "%~dp0..\producer"
echo ==== PRODUCER : http://localhost:8085 ====
call mvnw.cmd spring-boot:run
echo.
echo [PRODUCER berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
