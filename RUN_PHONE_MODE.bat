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
echo PHONE MODE: use only on a trusted private Wi-Fi network.
echo Do not expose this HTTP server to public Wi-Fi or the Internet.
echo Open the phone URL shown below on your phone.
echo If prompted by Windows Firewall, allow Private networks only.
echo Keep this window open while using Figure. Ctrl+C stops it.
start "" powershell -NoProfile -Command "Start-Sleep -Seconds 2; Start-Process 'http://127.0.0.1:8080'"
java -cp out Main --lan
pause
