@echo off
setlocal enabledelayedexpansion

echo ========================================
echo    MFA Demo - Quick Start
echo ========================================
echo.

:: Check Java
echo [1/4] Checking Java installation...
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [X] Java not found. Please install Java 17+
    pause
    exit /b 1
)

echo [OK] Java found
echo.

:: Check Docker
echo [2/4] Checking Docker...
where docker >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Docker found
    echo Starting PostgreSQL container...
    docker-compose up -d postgres
    if !errorlevel! equ 0 (
        echo [OK] PostgreSQL started
        timeout /t 3 >nul
        set "DB_MODE=PostgreSQL"
        set "PROFILE="
    ) else (
        echo [!] Failed to start PostgreSQL
        echo [!] Falling back to H2 in-memory database
        set "DB_MODE=H2 (in-memory)"
        set "PROFILE=-Dspring-boot.run.profiles=dev"
    )
) else (
    echo [!] Docker not found
    echo [!] Using H2 in-memory database
    set "DB_MODE=H2 (in-memory)"
    set "PROFILE=-Dspring-boot.run.profiles=dev"
)
echo.

:: Build
echo [3/4] Building application...
call mvnw.cmd clean package -DskipTests
if %errorlevel% neq 0 (
    echo [X] Build failed
    pause
    exit /b 1
)

echo [OK] Build successful
echo.

:: Run
echo [4/4] Starting application...
echo ========================================
echo   Database: %DB_MODE%
echo   Server: http://localhost:8080
echo   Admin: admin / Admin@12345
echo ========================================
echo.
echo Press Ctrl+C to stop
echo.

call mvnw.cmd spring-boot:run %PROFILE%
