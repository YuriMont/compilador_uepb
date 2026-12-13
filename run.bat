@echo off
if "%~1"=="" (
    echo Uso: run.bat ^<arquivo.uepb^>
    exit /b 1
)

./mvnw exec:java -Dexec.args="%~1"
