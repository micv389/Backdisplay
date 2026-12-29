@echo off
setlocal
cd /d "%~dp0"
if "%VERSION_NAME%"=="" set VERSION_NAME=1.0
if "%VERSION_CODE%"=="" set VERSION_CODE=1
echo Baue Backdisplay v%VERSION_NAME% (Code %VERSION_CODE%)...
call gradlew.bat :app:assembleDebug --no-daemon
if errorlevel 1 exit /b 1
copy /Y app\build\outputs\apk\debug\app-debug.apk Backdisplay_v%VERSION_NAME%.apk >nul
echo Fertig: Backdisplay_v%VERSION_NAME%.apk
endlocal
