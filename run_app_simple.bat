@echo off
cd /d "%~dp0"
echo ========================================
echo Airport Passenger Maintenance System
echo ========================================
echo.
echo Starting application...
echo Please wait for the GUI window to appear...
echo.
java -jar target/airport-passenger-maintenance-1.0.0.jar
if errorlevel 1 (
    echo.
    echo ERROR: Application failed to start!
    echo Please check the error messages above.
    pause
)

