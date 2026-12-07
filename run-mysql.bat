@echo off
rem ============================================================
rem  Chay voi MySQL Server (profile "mysql").
rem  Yeu cau: MySQL 8 dang chay o cong 3306. Sua user/mat khau trong
rem  src\main\resources\application-mysql.properties neu khac root/123456.
rem ============================================================
chcp 65001 >nul
cd /d "%~dp0"
if not exist "target\hotel-management.jar" (
    call mvn -q -DskipTests package
    if errorlevel 1 (
        pause
        exit /b 1
    )
)
start "" cmd /c "timeout /t 20 >nul & start http://localhost:8080"
java -Dfile.encoding=UTF-8 -jar target\hotel-management.jar --spring.profiles.active=mysql
pause
