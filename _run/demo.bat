@echo off
title DEMO ABL MICROSERVICES
cd /d "%~dp0.."
echo =======================================================================
echo   MENJALANKAN DEMO LENGKAP ABL MICROSERVICES
echo   Urutan: PRODUK -> PELANGGAN -> ORDER -> CQRS -> AUTH
echo =======================================================================
echo.
bash _run/demo.sh
echo.
echo Demo telah selesai. Tekan sembarang tombol untuk keluar...
pause >nul
