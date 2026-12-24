@echo off
title Vehicle Rental Microservices Launcher
set "BASE=%~dp0"

echo ========================================================
echo   Vehicle Rental ^& Booking System - Microservices Start
echo ========================================================
echo.

echo [1/9] Starting eureka-server (port 8761)...
start "eureka-server :8761" cmd /k "cd /d "%BASE%Eureka-server" && mvnw.cmd spring-boot:run"

echo Waiting 15 seconds for Eureka Server to initialize...
timeout /t 15 /nobreak >nul

echo [2/9] Starting customer-service (port 8081)...
start "customer-service :8081" cmd /k "cd /d "%BASE%customer-service" && mvnw.cmd spring-boot:run"

echo [3/9] Starting vehicle-service (port 8082)...
start "vehicle-service :8082" cmd /k "cd /d "%BASE%vehicle-service" && mvnw.cmd spring-boot:run"

echo [4/9] Starting driver-service (port 8083)...
start "driver-service :8083" cmd /k "cd /d "%BASE%driver-service" && mvnw.cmd spring-boot:run"

echo [5/9] Starting booking-service (port 8084)...
start "booking-service :8084" cmd /k "cd /d "%BASE%booking-service" && mvnw.cmd spring-boot:run"

echo [6/9] Starting payment-service (port 8085)...
start "payment-service :8085" cmd /k "cd /d "%BASE%payment-service" && mvnw.cmd spring-boot:run"

echo [7/9] Starting trip-service (port 8086)...
start "trip-service :8086" cmd /k "cd /d "%BASE%trip-service" && mvnw.cmd spring-boot:run"

echo [8/9] Starting feedback-service (port 8087)...
start "feedback-service :8087" cmd /k "cd /d "%BASE%feedback-service" && mvnw.cmd spring-boot:run"

echo [9/9] Starting frontend-service (Thymeleaf UI, port 8080)...
start "frontend-service :8080" cmd /k "cd /d "%BASE%frontend-service" && mvnw.cmd spring-boot:run"

echo.
echo All 9 services launched!
echo   - Eureka Dashboard : http://localhost:8761
echo   - Web UI (Frontend): http://localhost:8080
echo.
pause
