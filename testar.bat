@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\Main.java test\TaskFlowTest.java
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out TaskFlowTest
