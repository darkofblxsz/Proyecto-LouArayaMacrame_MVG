@echo off
title Lou Araya Macrame - APK firmado
cd /d "%~dp0"

echo ==========================================
echo   LOU ARAYA MACRAME - VALIDAR Y COMPILAR
echo ==========================================
echo.

if not exist keystore.properties (
    echo ERROR: Configura keystore.properties con tu llave privada antes de continuar.
    exit /b 1
)

call gradlew.bat testDebugUnitTest
if errorlevel 1 (
    echo.
    echo ERROR: Fallaron las pruebas unitarias.
    pause
    exit /b 1
)

call gradlew.bat assembleRelease
if errorlevel 1 (
    echo.
    echo ERROR: No se pudo generar el APK release.
    echo Revisa Android Studio, Android SDK y keystore.properties.
    pause
    exit /b 1
)

echo.
if not exist "app\build\outputs\apk\release\app-release.apk" (
    echo ERROR: No se encontro el APK firmado esperado.
    exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\VerificarApk.ps1
if errorlevel 1 exit /b 1
echo APK generado y firma verificada en:
echo app\build\outputs\apk\release\app-release.apk
echo.
pause
