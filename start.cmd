@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\check-artifact.ps1
if errorlevel 1 (
  pause
  exit /b 1
)
java -jar campusly.jar %*
pause
