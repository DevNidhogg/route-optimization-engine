@echo off
setlocal
cd /d "%~dp0"
(
 echo Java on PATH:
 where java
 java -version
 echo JAVA_HOME:
 if defined JAVA_HOME echo %JAVA_HOME%
 echo Compiled application:
 dir dist\app.jar
 if exist last-run.log type last-run.log
) > diagnostico.txt 2>&1
type diagnostico.txt
pause
