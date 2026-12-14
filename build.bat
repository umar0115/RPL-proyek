@echo off
rem Kompilasi dan jalankan aplikasi (butuh JDK 8+ dan lib\mysql-connector-j-*.jar).
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
echo Kompilasi selesai. Menjalankan aplikasi...
java -cp "out;lib/*" tokosembako.App
