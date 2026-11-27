@echo off
setlocal
set "ROOT=%~dp0"

if /i "%~1"=="backend" (
  cd /d "%ROOT%backend" || exit /b 1
  .\mvnw.cmd spring-boot:run
  exit /b %ERRORLEVEL%
)

if /i "%~1"=="frontend" (
  cd /d "%ROOT%frontend" || exit /b 1
  npm run dev
  exit /b %ERRORLEVEL%
)

if "%~1" neq "" (
  echo Uso: %~nx0
  exit /b 1
)

if not exist "%ROOT%backend\mvnw.cmd" (
  echo Maven Wrapper nao encontrado em: %ROOT%backend
  exit /b 1
)

if not exist "%ROOT%frontend\package.json" (
  echo package.json nao encontrado em: %ROOT%frontend
  exit /b 1
)

start "DDA Backend" cmd /k call "%~f0" backend
start "DDA Frontend" cmd /k call "%~f0" frontend
