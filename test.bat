@echo off
setlocal
cd /d "%~dp0"
call build.bat || exit /b 1
if not exist build\tests mkdir build\tests
javac --release 17 -encoding UTF-8 -cp build\classes -d build\tests src\test\java\*.java || exit /b 1
java -cp "build\classes;build\tests" SmokeTest
exit /b %errorlevel%
