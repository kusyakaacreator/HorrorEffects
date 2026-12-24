@echo off
call "%~dp0gradlew.bat" build --no-daemon
if errorlevel 1 exit /b %errorlevel%
echo.
echo Built jar: build\libs\HorrorEffects-1.0.0.jar
