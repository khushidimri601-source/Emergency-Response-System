@echo off
title Emergency Response System Launcher
color 0C
echo.
echo  ╔══════════════════════════════════════════════════════════╗
echo  ║                                                          ║
echo  ║         🚨 EMERGENCY RESPONSE SYSTEM 🚨                  ║
echo  ║                                                          ║
echo  ╚══════════════════════════════════════════════════════════╝
echo.
echo Opening browser to Emergency Response System...
echo.
timeout /t 2 /nobreak >nul
start "" "http://localhost:8080"
echo.
echo ✅ Browser should now be opening with the app!
echo.
echo If browser didn't open, copy this link manually:
echo http://localhost:8080
echo.
pause
