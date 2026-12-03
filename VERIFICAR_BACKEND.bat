@echo off
setlocal
cd /d "%~dp0"
docker ps --filter "name=louaraya"
echo.
echo Probando API de productos:
curl.exe --fail --show-error --max-time 10 http://localhost:8080/api/productos
if errorlevel 1 echo Error de conexion. Ejecuta docker logs --tail 100 louaraya_backend
 echo.
pause
