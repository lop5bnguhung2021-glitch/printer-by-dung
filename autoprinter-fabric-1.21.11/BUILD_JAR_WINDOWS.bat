@echo off
chcp 65001 >nul
echo ==========================================
echo   Auto Printer - Tu dong build file .jar
echo ==========================================
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [!] Chua thay Java 21. Dang thu cai qua winget...
    winget install --id EclipseAdoptium.Temurin.21.JDK -e --silent
    echo Hay dong cua so nay va chay lai BUILD_JAR_WINDOWS.bat sau khi cai xong Java 21.
    pause
    exit /b 1
)
where gradle >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [!] Chua thay Gradle. Dang thu cai qua winget...
    winget install --id Gradle.Gradle -e --silent
    echo Hay dong cua so nay va chay lai BUILD_JAR_WINDOWS.bat sau khi cai xong Gradle.
    pause
    exit /b 1
)
echo [+] Dang bien dich autoprinter-1.0.0.jar ...
call gradle build
if %ERRORLEVEL% EQU 0 (
    echo [OK] Build thanh cong! Dang mo thu muc build\libs ...
    explorer "%~dp0build\libs"
) else (
    echo [LOI] Build that bai. Kiem tra phien ban Java 21 va ket noi mang.
)
pause
