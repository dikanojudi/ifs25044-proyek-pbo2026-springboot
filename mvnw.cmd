@echo off
rem ----------------------------------------------------------------------------
rem Maven Wrapper (script-only) untuk Windows.
rem Mengunduh Maven sesuai .mvn\wrapper\maven-wrapper.properties lalu menjalankannya.
rem ----------------------------------------------------------------------------
setlocal EnableDelayedExpansion
set "BASE_DIR=%~dp0"
set "PROPS=%BASE_DIR%.mvn\wrapper\maven-wrapper.properties"

if not exist "%PROPS%" (
  echo ERROR: %PROPS% tidak ditemukan 1>&2
  exit /b 1
)

for /f "usebackq tokens=1,* delims==" %%A in (`findstr /b "distributionUrl=" "%PROPS%"`) do set "URL=%%B"
for %%F in ("%URL%") do set "FILE=%%~nxF"
set "NAME=%FILE:-bin.tar.gz=%"

if defined MAVEN_USER_HOME (set "M2DIR=%MAVEN_USER_HOME%") else (set "M2DIR=%USERPROFILE%\.m2")
set "DIST_DIR=%M2DIR%\wrapper\dists\%NAME%"
set "MVN_CMD=%DIST_DIR%\%NAME%\bin\mvn.cmd"

if not exist "%MVN_CMD%" (
  echo Mengunduh Maven: %URL% 1>&2
  if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -OutFile '%DIST_DIR%\%FILE%'"
  if errorlevel 1 exit /b 1
  tar -xzf "%DIST_DIR%\%FILE%" -C "%DIST_DIR%"
  if errorlevel 1 exit /b 1
  del "%DIST_DIR%\%FILE%"
)

call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
