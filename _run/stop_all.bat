@echo off
title STOP ALL MICROSERVICES
echo =======================================================================
echo   MENGHENTIKAN SEMUA SERVICE DAN MENUTUP JENDELA CMD
echo   Port: 8761, 9001, 8081, 8082, 8083, 8085, 8086, 8087, 8088
echo =======================================================================

echo Menutup semua proses microservices dan jendela CMD terkait...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ports = 8761, 9001, 8081, 8082, 8083, 8085, 8086, 8087, 8088; Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in $ports } | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }; Get-CimInstance Win32_Process | Where-Object { ($_.CommandLine -like '*spring-boot:run*' -or $_.CommandLine -like '*run_all.bat*' -or $_.CommandLine -like '*consumer*' -or $_.CommandLine -like '*producer*') -and $_.ProcessId -ne $PID } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }; Get-Process cmd -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -match 'EUREKA|PRODUK|PELANGGAN|ORDER|AUTH|EMAIL|GATEWAY|CONSUMER|PRODUCER|RUN ALL MICROSERVICES' } | Stop-Process -Force -ErrorAction SilentlyContinue"

echo.
echo Semua service dan jendela CMD berhasil dihentikan.
pause
