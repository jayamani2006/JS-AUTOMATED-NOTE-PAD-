@echo off
title JS NotePad
cd /d "%~dp0"
echo Starting JS NotePad...
call mvn javafx:run -q
if errorlevel 1 (
    echo.
    echo ERROR: Failed to start. Make sure Maven is installed.
    pause
)
