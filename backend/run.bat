@echo off
setlocal
echo ========================================================
echo   Starting EasySport Spring Boot Backend on Port 8080
echo ========================================================
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where java.exe >nul 2>&1 || (
    echo Java not found. Install a JDK and set JAVA_HOME.
    exit /b 1
)
where mvn.cmd >nul 2>&1 || (
    echo Maven not found. Add the Maven bin directory to PATH.
    exit /b 1
)
cd /d "%~dp0"
rem Existing terminals may predate the user-level Mailjet configuration.
powershell.exe -NoProfile -Command "foreach ($key in 'MAILJET_API_KEY','MAILJET_SECRET_KEY','MAILJET_SENDER_EMAIL') { if (-not [Environment]::GetEnvironmentVariable($key)) { [Environment]::SetEnvironmentVariable($key,[Environment]::GetEnvironmentVariable($key,'User'),'Process') } }; & mvn.cmd spring-boot:run; exit $LASTEXITCODE"
exit /b %errorlevel%
