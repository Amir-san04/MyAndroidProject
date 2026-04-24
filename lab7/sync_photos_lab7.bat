@echo off
setlocal

:: Попытка найти путь к ADB автоматически
set "ADB_EXE=adb"
where adb >nul 2>nul
if %errorlevel% neq 0 (
    if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
        set "ADB_EXE=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
    ) else if defined ANDROID_HOME (
        if exist "%ANDROID_HOME%\platform-tools\adb.exe" (
            set "ADB_EXE=%ANDROID_HOME%\platform-tools\adb.exe"
        )
    )
)

:: Настройки путей для Lab7
set "PACKAGE_NAME=com.example.lab7"
set "REMOTE_PATH=/sdcard/Android/data/%PACKAGE_NAME%/files/Pictures/"
set "PROJECT_PHOTO_DIR=%~dp0lab7_photos"
set "DESKTOP_PHOTO_DIR=%USERPROFILE%\Desktop\lab7_photos"

if not exist "%PROJECT_PHOTO_DIR%" mkdir "%PROJECT_PHOTO_DIR%"
if not exist "%DESKTOP_PHOTO_DIR%" mkdir "%DESKTOP_PHOTO_DIR%"

echo ======================================================
echo    AUTO-SYNC LAB7 STARTED (Checking every 5 seconds)
echo    Source: %REMOTE_PATH%
echo    Close this window to stop syncing.
echo ======================================================
echo.

:loop
:: Синхронизация из папки приложения на компьютер
"%ADB_EXE%" pull "%REMOTE_PATH%." "%PROJECT_PHOTO_DIR%/" >nul 2>&1
"%ADB_EXE%" pull "%REMOTE_PATH%." "%DESKTOP_PHOTO_DIR%/" >nul 2>&1

:: Небольшая задержка перед следующей проверкой
timeout /t 5 /nobreak >nul
goto loop
