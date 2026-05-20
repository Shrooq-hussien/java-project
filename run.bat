@echo off
cd /d "%~dp0"
if not exist out mkdir out
echo Compiling Aether...
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
    echo Build failed.
    del sources.txt 2>nul
    pause
    exit /b 1
)
del sources.txt 2>nul
echo Starting Aether...
java -cp out com.aether.app.AetherApp
