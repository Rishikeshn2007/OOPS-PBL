@echo off
setlocal
cd /d "%~dp0"
set "BUILD_STAGE=Checking build tools"
>build.log echo Campusly build started %date% %time%
where java >nul 2>&1
if errorlevel 1 (
  >>build.log echo ERROR: Java is not on PATH. Install a JDK 17 or newer.
  goto :failed
)
where npm >nul 2>&1
if errorlevel 1 (
  >>build.log echo ERROR: npm is not on PATH. Install Node.js, then open a new terminal.
  goto :failed
)
set "BUILD_STAGE=Preparing project-local Maven"
echo Preparing Maven automatically...
call "%~dp0mvnw.cmd" -version >>build.log 2>&1
if errorlevel 1 (
  goto :failed
)
set "BUILD_STAGE=Installing frontend dependencies"
echo [1/4] %BUILD_STAGE%...
cd frontend
call npm ci >>"..\build.log" 2>&1
if errorlevel 1 goto :failed
set "BUILD_STAGE=Building React"
echo [2/4] %BUILD_STAGE%...
call npm run build >>"..\build.log" 2>&1
if errorlevel 1 goto :failed
cd ..
if not exist frontend\dist\index.html (
  >>build.log echo ERROR: React build did not produce frontend\dist\index.html.
  goto :failed
)
if not exist backend\src\main\resources\static mkdir backend\src\main\resources\static
xcopy /E /I /Y frontend\dist backend\src\main\resources\static >>build.log 2>&1
if errorlevel 1 goto :failed
set "BUILD_STAGE=Testing and packaging Java"
echo [3/4] %BUILD_STAGE%...
cd backend
call "%~dp0mvnw.cmd" clean verify >>"..\build.log" 2>&1
if errorlevel 1 goto :failed
cd ..
set "BUILD_STAGE=Replacing campusly.jar"
echo [4/4] %BUILD_STAGE%...
if not exist backend\target\campusly-1.0.0.jar (
  >>build.log echo ERROR: Maven did not produce backend\target\campusly-1.0.0.jar.
  goto :failed
)
copy /Y backend\target\campusly-1.0.0.jar campusly.jar >>build.log 2>&1
if errorlevel 1 (
  >>build.log echo Stop any running Campusly server with Ctrl+C before replacing its JAR.
  goto :failed
)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\check-artifact.ps1 >>build.log 2>&1
if errorlevel 1 goto :failed
echo BUILD SUCCESS: campusly.jar now includes Google sign-in and .env support.
echo Stop any old server with Ctrl+C, then run start.cmd.
echo Full log: "%~dp0build.log"
exit /b 0

:failed
cd /d "%~dp0"
echo.
echo BUILD FAILED during: %BUILD_STAGE%
echo The existing campusly.jar has NOT been confirmed as updated.
echo Last build messages:
powershell.exe -NoProfile -Command "Get-Content -LiteralPath 'build.log' -Tail 60"
echo.
echo Full log: "%~dp0build.log"
pause
exit /b 1
