@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>&1 || (echo Install JDK 17 and add it to PATH. & exit /b 1)
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist
javac --release 17 -encoding UTF-8 -d build\classes src\main\java\*.java || exit /b 1
jar --create --file dist\app.jar --main-class Main -C build\classes . || exit /b 1
