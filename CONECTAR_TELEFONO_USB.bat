@echo off
setlocal
cd /d "%~dp0"
set "ADB=adb.exe"
where adb.exe >nul 2>&1
if errorlevel 1 (
  set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
  if defined ANDROID_HOME if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
)
"%ADB%" devices -l
if errorlevel 1 goto error
if not "%~1"=="" (
  "%ADB%" -s "%~1" reverse tcp:8080 tcp:8080
) else (
  "%ADB%" -d reverse tcp:8080 tcp:8080
)
if errorlevel 1 goto error
echo.
echo Puerto 8080 conectado por USB. En la app: Servidor - USB - Guardar y conectar.
echo Mantener Docker activo y el cable conectado.
pause
exit /b 0
:error
echo No se pudo configurar ADB. Activa Depuracion USB, acepta la autorizacion y conecta un solo telefono.
echo Si hay varios dispositivos, ejecuta este archivo con el serial de adb devices.
pause
exit /b 1
