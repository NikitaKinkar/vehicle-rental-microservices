@echo off
echo Stopping all Vehicle Rental microservices on ports 8080-8087 and 8761...
for %%P in (8761 8080 8081 8082 8083 8084 8085 8086 8087) do (
  for /f "tokens=5" %%A in ('netstat -ano ^| findstr ":%%P " ^| findstr "LISTENING"') do (
    echo Stopping PID %%A on port %%P...
    taskkill /PID %%A /F >nul 2>&1
  )
)
echo Done.
pause
