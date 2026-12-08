@echo off
setlocal
chcp 65001 > nul
cd /d "%~dp0"
set "SHOP_BUILD_DIR="
for /f "delims=" %%A in ('powershell -NoProfile -Command "$ErrorActionPreference = 'Stop'; $path = Join-Path ([IO.Path]::GetTempPath()) ('shopping-mall-' + [guid]::NewGuid().ToString('N')); (New-Item -ItemType Directory -Path $path).FullName"') do set "SHOP_BUILD_DIR=%%A"
if not defined SHOP_BUILD_DIR exit /b 1
javac -encoding UTF-8 -d "%SHOP_BUILD_DIR%" src\*.java
set "SHOP_EXIT_CODE=%errorlevel%"
if not "%SHOP_EXIT_CODE%"=="0" goto cleanup
for /f "tokens=1,2" %%A in ('powershell -NoProfile -Command "$size = $Host.UI.RawUI.WindowSize; [string]$size.Width + ' ' + [string]$size.Height" 2^>nul') do (
    set "SHOP_COLUMNS=%%A"
    set "SHOP_ROWS=%%B"
)
java -Dfile.encoding=UTF-8 -cp "%SHOP_BUILD_DIR%" Main
set "SHOP_EXIT_CODE=%errorlevel%"

:cleanup
powershell -NoProfile -Command "$path = Get-Item -LiteralPath $env:SHOP_BUILD_DIR; $parent = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd([IO.Path]::DirectorySeparatorChar); if ($path.PSIsContainer -and $path.Parent.FullName -eq $parent -and $path.Name -match '^shopping-mall-[a-f0-9]{32}$') { Remove-Item -LiteralPath $path.FullName -Recurse -Force }"
exit /b %SHOP_EXIT_CODE%
