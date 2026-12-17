@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
set "SPRING_PROFILES_ACTIVE=demo"
set "SERVER_ADDRESS=127.0.0.1"
set "SERVER_PORT=8080"
if /i "%~1"=="--offline" goto run
echo Building the demo with Node.js, Maven and JDK 17...
call npm.cmd --prefix frontend ci --no-audit --no-fund
if errorlevel 1 goto fail
call npm.cmd --prefix frontend test
if errorlevel 1 goto fail
call npm.cmd --prefix frontend run build
if errorlevel 1 goto fail
call mvn.cmd -B -ntp -f backend\pom.xml -Pweb clean verify
if errorlevel 1 goto fail
if /i "%~1"=="--build-only" exit /b 0
:run
if not exist "backend\target\online-edu-platform-1.0.0.jar" (
    echo No demo jar. Run start-demo.cmd once with internet access.
    goto fail
)
echo Open http://127.0.0.1:8080/ after startup. Press Ctrl+C to stop.
echo The demo database is in memory. Stopping the app clears all demo data.
java -jar "backend\target\online-edu-platform-1.0.0.jar"
if errorlevel 1 goto fail
exit /b 0
:fail
echo Demo failed. See the error above and README.md for help.
if /i not "%~1"=="--build-only" pause
exit /b 1
