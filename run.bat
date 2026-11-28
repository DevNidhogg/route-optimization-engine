@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -version >nul 2>&1
if errorlevel 1 goto nojava
if not exist "dist\app.jar" goto build
:start
"%JAVA%" -Dfile.encoding=UTF-8 -jar "dist\app.jar" %* > "last-run.log" 2>&1
set "RC=%ERRORLEVEL%"
if "%RC%"=="0" exit /b 0
echo.
echo Application could not start. Details:
type "last-run.log"
echo.
echo Requires Java 17 or newer. Run diagnostico.bat for details.
pause
exit /b %RC%
:build
call build.bat
if errorlevel 1 (pause & exit /b 1)
goto start
:nojava
echo Java was not found. Install JDK 17 or newer, or set JAVA_HOME.
pause
exit /b 1
