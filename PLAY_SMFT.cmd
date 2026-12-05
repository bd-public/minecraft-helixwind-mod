@echo off
setlocal
cd /d "%~dp0"
python -B tools\play.py --smft
if errorlevel 1 goto failed
if exist "%USERPROFILE%\.jdks\corretto-25\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\.jdks\corretto-25"
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
call gradlew.bat --offline -PsmftPlay -PfieldStation runClient
if not errorlevel 1 exit /b 0
:failed
echo Minecraft could not start. See the error above.
pause
exit /b 1
