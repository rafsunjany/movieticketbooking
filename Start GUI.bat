@echo off
title Movie Ticket Booking System
cd /d "%~dp0"
if not exist MovieTicketBooking.jar (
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
)
java -jar MovieTicketBooking.jar
if errorlevel 1 (
    echo Could not start. Please install Java 8 or newer.
    pause
)
