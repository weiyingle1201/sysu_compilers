@echo off
REM Build script for Agenda Management System
REM This script compiles all Java source files

echo ========================================
echo     Building Agenda Management System
echo ========================================
echo.

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Clean bin directory
echo Cleaning bin directory...
del /Q bin\agenda\*.class >nul 2>&1
del /Q bin\agenda\exception\*.class >nul 2>&1
rmdir bin\agenda\exception >nul 2>&1
rmdir bin\agenda >nul 2>&1

REM Compile source files
echo Compiling Java source files...
javac -d bin -encoding UTF-8 -sourcepath src src\agenda\AgendaApp.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo     Build completed successfully!
    echo ========================================
) else (
    echo.
    echo ========================================
    echo     Build failed!
    echo ========================================
)

echo.
