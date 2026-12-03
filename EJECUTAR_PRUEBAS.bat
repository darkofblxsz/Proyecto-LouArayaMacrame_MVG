@echo off
setlocal
cd /d "%~dp0"
echo [1/3] Pruebas unitarias de Android y reporte JaCoCo
rem Elimina solo reportes generados para evitar reutilizar un informe anterior.
if exist "app\build\reports\coverage" rmdir /s /q "app\build\reports\coverage"
call gradlew.bat :app:testDebugUnitTest :app:createDebugUnitTestCoverageReport
if errorlevel 1 exit /b 1
echo [2/3] Pruebas y cobertura del backend
pushd backend
call gradlew.bat test jacocoTestReport
set "RESULTADO=%ERRORLEVEL%"
popd
if not "%RESULTADO%"=="0" exit /b %RESULTADO%
echo [3/3] Pruebas del microservicio de clima
pushd servicio-clima
call gradlew.bat test jacocoTestReport
set "RESULTADO=%ERRORLEVEL%"
popd
if not "%RESULTADO%"=="0" exit /b %RESULTADO%
echo Comprobando cobertura de toda la aplicacion Android
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\VerificarCobertura.ps1
exit /b %ERRORLEVEL%
