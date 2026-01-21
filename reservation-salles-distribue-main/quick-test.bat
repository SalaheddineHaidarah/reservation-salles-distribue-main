@echo off
echo ========================================
echo Quick Test - Reservation System
echo ========================================
echo.

echo Step 1: Testing REST API...
echo.

echo [1/5] Testing availability check...
curl -s "http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=10:00&fin=11:00"
echo.
echo.

timeout /t 2 /nobreak >nul

echo [2/5] Creating a reservation...
curl -s -X POST http://localhost:8081/api/reservations -H "Content-Type: application/json" -d "{\"utilisateur\":\"testuser\",\"salleId\":1,\"date\":\"2026-01-25\",\"heureDebut\":\"10:00\",\"heureFin\":\"11:00\"}"
echo.
echo.

timeout /t 2 /nobreak >nul

echo [3/5] Listing reservations for user 'alice'...
curl -s "http://localhost:8081/api/reservations/user/alice"
echo.
echo.

timeout /t 2 /nobreak >nul

echo [4/5] Testing conflict - trying to book same slot...
curl -s -X POST http://localhost:8081/api/reservations -H "Content-Type: application/json" -d "{\"utilisateur\":\"bob\",\"salleId\":1,\"date\":\"2026-01-25\",\"heureDebut\":\"10:30\",\"heureFin\":\"11:30\"}"
echo.
echo.

timeout /t 2 /nobreak >nul

echo [5/5] Checking SOAP WSDL availability...
curl -s "http://localhost:8080/soap/reservation?wsdl" | findstr "wsdl:definitions" >nul
if %errorlevel% == 0 (
    echo SOAP service is running!
) else (
    echo SOAP service not available
)
echo.

echo ========================================
echo Test completed!
echo ========================================
echo.
echo To see detailed test guide, check TESTING_GUIDE.md
pause
