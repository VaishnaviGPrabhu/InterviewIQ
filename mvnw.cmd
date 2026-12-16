@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper for Windows
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set "WRAPPER_PROPERTIES=%~dp0.mvn\wrapper\maven-wrapper.properties"
for /f "usebackq tokens=1,2 delims==" %%a in ("%WRAPPER_PROPERTIES%") do (
    if "%%a"=="distributionUrl" set "MVNW_URL=%%b"
)

if "%MVNW_URL%"=="" (
    echo ERROR: distributionUrl not found in %WRAPPER_PROPERTIES% >&2
    exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ErrorActionPreference = 'Stop'; " ^
    "$url = '%MVNW_URL%'; " ^
    "$zipName = [System.IO.Path]::GetFileName($url); " ^
    "$baseDir = Join-Path $env:USERPROFILE '.m2\wrapper\dists\apache-maven-3.9.9'; " ^
    "$mvnBin = Join-Path $baseDir 'apache-maven-3.9.9\bin\mvn.cmd'; " ^
    "if (-not (Test-Path $mvnBin)) { " ^
    "  New-Item -ItemType Directory -Force -Path $baseDir | Out-Null; " ^
    "  $zipPath = Join-Path $baseDir $zipName; " ^
    "  if (-not (Test-Path $zipPath)) { " ^
    "    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
    "    Invoke-WebRequest -Uri $url -OutFile $zipPath; " ^
    "  } " ^
    "  Add-Type -AssemblyName System.IO.Compression.FileSystem; " ^
    "  [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $baseDir); " ^
    "  Remove-Item $zipPath -Force; " ^
    "} " ^
    "Write-Output $mvnBin" > "%TEMP%\mvnw_path.txt"

if errorlevel 1 exit /b 1
set /p MVN_CMD=<"%TEMP%\mvnw_path.txt"
del "%TEMP%\mvnw_path.txt" >nul 2>&1

call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
