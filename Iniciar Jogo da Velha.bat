@echo off
setlocal
cd /d "%~dp0"

set "MAVEN_HOME=%USERPROFILE%\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2"
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Nao encontrei o Maven em:
    echo %MAVEN_HOME%
    echo.
    echo Edite este arquivo e ajuste MAVEN_HOME para a pasta onde extraiu o Maven.
    pause
    exit /b 1
)

call "%MAVEN_HOME%\bin\mvn.cmd" -q compile exec:java -Dexec.args="jogos/JogoDaVelha.json"
if errorlevel 1 (
    echo.
    echo O Jogo da Velha nao iniciou. Confira as mensagens acima.
    pause
)
endlocal
