@echo off
rem Build lai file jar va chay toan bo kiem thu tu dong (JUnit)
chcp 65001 >nul
cd /d "%~dp0"
call mvn clean package
pause
