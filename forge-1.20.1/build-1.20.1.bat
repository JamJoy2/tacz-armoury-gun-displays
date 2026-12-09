@echo off
rem Builds TaCZ Armoury for Forge 1.20.1. Output: build\libs\tacz_armoury-1.20.1-<version>.jar
cd /d "%~dp0"
echo Building TaCZ Armoury (Forge 1.20.1)... the first build downloads Forge, give it a few minutes.
call gradlew.bat build > build-log.txt 2>&1
if errorlevel 1 (echo BUILD FAILED - see build-log.txt) else (echo BUILD OK - jar is in build\libs)
echo done> build-finished.txt
pause
