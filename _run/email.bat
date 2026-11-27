@echo off
title EMAIL NOTIFICATION
cd /d "%~dp0..\email"
echo ==== EMAIL : http://localhost:8086 ====
call mvnw.cmd spring-boot:run
echo.
echo [EMAIL berhenti] Tekan tombol apa saja untuk menutup...
pause >nul
