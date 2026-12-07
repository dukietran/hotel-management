@echo off
rem ============================================================
rem  Chay website quan ly khach san (CSDL H2, khong can cai MySQL)
rem  Lan dau se build file jar (can Maven + Internet de tai thu vien).
rem  Sau khi khoi dong: http://localhost:8080
rem ============================================================
chcp 65001 >nul
cd /d "%~dp0"
if not exist "target\hotel-management.jar" (
    echo [1/2] Dang build du an, vui long cho...
    call mvn -q -DskipTests package
    if errorlevel 1 (
        echo Build that bai. Kiem tra JDK 17 va Maven.
        pause
        exit /b 1
    )
)
echo [2/2] Dang khoi dong ung dung tai http://localhost:8080 ...
echo       Tai khoan demo: quanly / letan / khach01 - mat khau 123456
echo       Nhan Ctrl+C de dung.
start "" cmd /c "timeout /t 15 >nul & start http://localhost:8080"
java -Dfile.encoding=UTF-8 -jar target\hotel-management.jar
pause
