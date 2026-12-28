@echo off
cd /d "%~dp0"
set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javac.exe" for /d %%d in ("%USERPROFILE%\.jdks\*") do if exist "%%d\bin\javac.exe" set "JDK=%%d"
if not exist "%JDK%\bin\javac.exe" (
  echo JDK bulunamadi. JDK 17 veya ustunu kurun ya da JAVA_HOME ayarlayin.
  pause
  exit /b 1
)
if not exist cikti mkdir cikti
"%JDK%\bin\javac.exe" -encoding UTF-8 -d cikti src\teknikservis\*.java src\teknikservis\veri\*.java src\teknikservis\servis\*.java src\teknikservis\ekran\*.java
if errorlevel 1 (
  pause
  exit /b 1
)
"%JDK%\bin\java.exe" -cp "cikti;lib\postgresql.jar" teknikservis.Uygulama
if errorlevel 1 pause
