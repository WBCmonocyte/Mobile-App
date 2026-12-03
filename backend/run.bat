@echo off
setlocal
echo ========================================================
echo   Starting EasySport Spring Boot Backend on Port 8080
echo ========================================================

if not defined JAVA_HOME set "JAVA_HOME="
if defined JAVA_HOME if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME="
if not defined JAVA_HOME (
    for /d %%J in ("%ProgramFiles%\Eclipse Adoptium\jdk-21*") do if not defined JAVA_HOME set "JAVA_HOME=%%~fJ"
)
if not defined JAVA_HOME (
    echo ERROR: Khong tim thay JDK 21. Hay cai JDK 21 hoac dat bien JAVA_HOME.
    pause
    exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn >nul 2>nul
if errorlevel 1 (
    echo ERROR: Khong tim thay Maven trong PATH.
    echo Hay cai Maven va them thu muc bin cua Maven vao PATH.
    pause
    exit /b 1
)

cd /d "%~dp0"
call mvn spring-boot:run
set "EXIT_CODE=%ERRORLEVEL%"
pause
exit /b %EXIT_CODE%
