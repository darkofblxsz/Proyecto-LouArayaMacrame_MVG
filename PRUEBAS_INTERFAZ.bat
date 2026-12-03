@echo off
cd /d "%~dp0"
echo Conecta un telefono autorizado o inicia el emulador.
call gradlew.bat :app:connectedDebugAndroidTest
exit /b %ERRORLEVEL%
