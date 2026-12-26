@echo off
setlocal
cd /d "%~dp0"
call gradlew.bat build deployToPrism
if errorlevel 1 (
    echo Build failed.
    pause
    exit /b %errorlevel%
)
echo Build complete.
echo Jar output: %~dp0build\libs
pause
