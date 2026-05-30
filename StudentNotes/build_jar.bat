@echo off
title JS NotePad - Build
cd /d "%~dp0"
echo Building JS NotePad fat JAR...
call mvn clean package -q
if errorlevel 1 (
    echo BUILD FAILED. Check errors above.
    pause
    exit /b 1
)
echo.
echo Build complete!
echo Output: target\StudentNotes-1.0-SNAPSHOT.jar
echo.
echo To run the JAR directly:
echo java -jar target\StudentNotes-1.0-SNAPSHOT.jar
pause
