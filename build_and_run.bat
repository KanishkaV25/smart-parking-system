@echo off
echo Building Smart Parking System...
cmd /c ""C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.1\plugins\maven\lib\maven3\bin\mvn.cmd" clean package -DskipTests"
if %errorlevel% neq 0 exit /b %errorlevel%

echo Starting Application on Port 9090...
java -jar target/parking-0.0.1-SNAPSHOT.jar
pause
