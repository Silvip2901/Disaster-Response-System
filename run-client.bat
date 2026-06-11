@echo off
echo ========================================
echo DRS-Enhanced - Starting Client
echo ========================================
echo Start run-server.bat first.
echo.

cd /d %~dp0

set PATH_TO_FX=%~dp0openjfx-25.0.3_windows-x64_bin-sdk\javafx-sdk-25.0.3\lib

java --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml ^
-cp out drs.Main

pause
