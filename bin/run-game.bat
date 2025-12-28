@echo off
cd /d "%~dp0"
call "%~dp0gradlew.bat" lwjgl3:run
pause
