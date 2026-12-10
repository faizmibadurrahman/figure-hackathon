@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo JDK 17 or newer is required. Install Java JDK and add it to PATH.
  pause
  exit /b 1
)
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
  echo Compilation failed. Check Java version and error messages.
  pause
  exit /b 1
)
echo Starting Figure on http://127.0.0.1:8080 (this computer only)
echo Keep this window open while using Figure. Ctrl+C stops it.
start "" powershell -NoProfile -Command "Start-Sleep -Seconds 2; Start-Process 'http://127.0.0.1:8080'"
java -cp out Main
pause
