@echo off
setlocal
rem Use the project-local Maven distribution; no global installation or PATH changes.
set "CAMPUSLY_MAVEN=%~dp0.tools\apache-maven-3.9.16\bin\mvn.cmd"
if not exist "%CAMPUSLY_MAVEN%" (
  powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\bootstrap-maven.ps1"
  if errorlevel 1 exit /b 1
)
rem Maven needs a JDK. Resolve JAVA_HOME from the Java already on PATH when absent.
if not defined JAVA_HOME (
  for /f "tokens=1,* delims==" %%A in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /C:"java.home ="') do (
    for /f "tokens=*" %%J in ("%%B") do set "JAVA_HOME=%%J"
  )
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo ERROR: A full JDK 17 or newer is required. Java on PATH must include javac.exe.
  exit /b 1
)
call "%CAMPUSLY_MAVEN%" %*
exit /b %ERRORLEVEL%
