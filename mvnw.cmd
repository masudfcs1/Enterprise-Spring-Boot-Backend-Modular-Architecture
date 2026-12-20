@echo off
setlocal enabledelayedexpansion

set "BASE_DIR=%~dp0"
set "PROPS=%BASE_DIR%.mvn\wrapper\maven-wrapper.properties"

if not exist "%PROPS%" (
    echo Missing %PROPS%
    exit /b 1
)

for /f "usebackq tokens=1,* delims==" %%A in ("%PROPS%") do (
    if "%%A"=="distributionUrl" set "DIST_URL=%%B"
)

for %%F in ("%DIST_URL%") do set "ZIP_NAME=%%~nxF"
set "DIST_NAME=%ZIP_NAME:.zip=%"
set "MAVEN_FOLDER=%DIST_NAME:-bin=%"
set "WRAPPER_HOME=%USERPROFILE%\.m2\wrapper\dists\%DIST_NAME%"
set "MVN_BIN=%WRAPPER_HOME%\%MAVEN_FOLDER%\bin\mvn.cmd"

if not exist "%MVN_BIN%" (
    if not exist "%WRAPPER_HOME%" mkdir "%WRAPPER_HOME%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%WRAPPER_HOME%\%ZIP_NAME%'; Expand-Archive -Path '%WRAPPER_HOME%\%ZIP_NAME%' -DestinationPath '%WRAPPER_HOME%' -Force; Remove-Item '%WRAPPER_HOME%\%ZIP_NAME%'"
    if errorlevel 1 exit /b 1
)

call "%MVN_BIN%" %*
exit /b %ERRORLEVEL%
