@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\Main.java
if errorlevel 1 (
    echo Falha na compilacao. Verifique se o JDK 21 esta instalado.
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out Main
