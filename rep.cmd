@echo off
setlocal
cd /d "%~dp0"
set "STUDIO=%USERPROFILE%\AppData\Local\Programs\Android Studio"
if not exist "%STUDIO%\bin\studio64.exe" set "STUDIO=%ProgramFiles%\Android\Android Studio"
if exist "%USERPROFILE%\AppData\Local\Programs\REP-JDK-21\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\AppData\Local\Programs\REP-JDK-21"
if not defined JAVA_HOME set "JAVA_HOME=%STUDIO%\jbr"
if not defined ANDROID_HOME set "ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk"
set "PATH=%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\emulator;%ANDROID_HOME%\cmdline-tools\latest\bin;%PATH%"
if /i "%~1"=="studio" goto studio
if /i "%~1"=="claude" goto claude
if /i "%~1"=="codex" goto codex
if /i "%~1"=="emulator" goto emulator
if /i "%~1"=="doctor" goto doctor
if "%~1"=="" goto default
call "%~dp0gradlew.bat" %*
exit /b %errorlevel%
:default
call "%~dp0gradlew.bat" assembleDebug testDebugUnitTest
exit /b %errorlevel%
:studio
start "" "%STUDIO%\bin\studio64.exe" "%CD%"
exit /b %errorlevel%
:claude
claude
exit /b %errorlevel%
:codex
codex
exit /b %errorlevel%
:emulator
emulator.exe -avd REP_API_36
exit /b %errorlevel%
:doctor
java -version
adb version
emulator.exe -list-avds
git --version
claude --version
codex --version
call "%~dp0gradlew.bat" --version
exit /b %errorlevel%
