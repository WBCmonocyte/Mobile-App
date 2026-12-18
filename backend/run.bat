@echo off
setlocal
echo ========================================================
echo   Starting EasySport Spring Boot Backend on Port 8080
echo ========================================================
set "JAVA_HOME=D:\Java\jdk-25"
set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn.cmd >nul 2>&1 || set "PATH=%PATH%;%USERPROFILE%\Downloads\apache-maven-3.10.0-bin\apache-maven-3.10.0\bin"
cd /d "%~dp0"
rem Existing terminals may predate the user-level Mailjet configuration.
powershell.exe -NoProfile -Command "foreach ($key in 'MAILJET_API_KEY','MAILJET_SECRET_KEY','MAILJET_SENDER_EMAIL') { if (-not [Environment]::GetEnvironmentVariable($key)) { [Environment]::SetEnvironmentVariable($key,[Environment]::GetEnvironmentVariable($key,'User'),'Process') } }; & mvn.cmd spring-boot:run; exit $LASTEXITCODE"
exit /b %errorlevel%
