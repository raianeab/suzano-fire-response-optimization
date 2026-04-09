@echo off
chcp 65001 >nul
title G02 - Backend + Frontend

set FRONTEND_PORT=5500
set API_PORT=8080

:: --- 1. Compilar e instalar o projeto Maven ---
echo Compilando o projeto...
call mvn -f "%~dp0pom.xml" install -DskipTests -q
if %ERRORLEVEL% neq 0 (
    echo Erro na compilacao. Corrija os erros acima e tente novamente.
    pause
    exit /b 1
)
echo Compilacao concluida.

:: --- 2. Iniciar o backend (API) ---
echo Iniciando API na porta %API_PORT%...
start "G02-API" cmd /c "mvn -f "%~dp0routing\pom.xml" exec:java -Dexec.mainClass="routing.server.ApiServer" -Dexec.jvmArgs="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8""

:: Aguardar a API subir
echo Aguardando API ficar disponivel...
timeout /t 10 /nobreak >nul

:: --- 3. Iniciar o frontend ---
echo Iniciando frontend na porta %FRONTEND_PORT%...
start "G02-Frontend" cmd /c "python -m http.server %FRONTEND_PORT% --directory "%~dp0webapps""

echo.
echo =========================================
echo   Backend:  http://localhost:%API_PORT%/api/alocacao
echo   Frontend: http://localhost:%FRONTEND_PORT%
echo =========================================
echo Feche as janelas do terminal para encerrar.
echo.
pause
