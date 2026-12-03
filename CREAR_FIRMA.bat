@echo off
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\CrearFirma.ps1
if errorlevel 1 exit /b 1
pause
