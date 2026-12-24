@echo off
setlocal EnableExtensions
set GRADLE_VERSION=8.8
set GRADLE_HOME=%USERPROFILE%\.gradle\horror-wrapper\gradle-%GRADLE_VERSION%
set GRADLE_ZIP=%USERPROFILE%\.gradle\horror-wrapper\gradle-%GRADLE_VERSION%-bin.zip
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%USERPROFILE%\.gradle\horror-wrapper" mkdir "%USERPROFILE%\.gradle\horror-wrapper"
  echo Downloading Gradle %GRADLE_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%GRADLE_ZIP%'; Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%USERPROFILE%\.gradle\horror-wrapper' -Force"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_HOME%\bin\gradle.bat" %*
exit /b %errorlevel%
