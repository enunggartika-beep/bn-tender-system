@echo off
REM BN Tender System - Run Script (Windows)
cd /d "%~dp0"

echo ============================================
echo   BN Tender System -- Buyer is King
echo ============================================
echo.

where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven not found. Please install Maven.
    echo    https://maven.apache.org/install.html
    pause
    exit /b 1
)

echo Building and launching...
echo.
mvn -q clean javafx:run
pause
