@echo off
title Build MovieTicketBooking.jar
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK not found. Please install JDK 8 or newer and add it to PATH.
    pause
    exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
jar cfe MovieTicketBooking.jar MovieBookingGUI -C out .
echo Successfully built MovieTicketBooking.jar!
pause
