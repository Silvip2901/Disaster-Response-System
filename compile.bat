@echo off
echo ========================================
echo DRS-Enhanced - Compiling Application
echo ========================================

cd /d %~dp0

set PATH_TO_FX=%~dp0openjfx-25.0.3_windows-x64_bin-sdk\javafx-sdk-25.0.3\lib
set MYSQL_JAR=%~dp0lib\mysql-connector-j-8.4.0.jar

mkdir out 2>nul

javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml ^
-cp "%MYSQL_JAR%" ^
-d out ^
src\main\java\drs\Main.java ^
src\main\java\drs\common\*.java ^
src\main\java\drs\client\*.java ^
src\main\java\drs\server\*.java ^
src\main\java\drs\controller\*.java ^
src\main\java\drs\model\*.java

xcopy /E /I /Y src\main\resources out\

echo.
if %errorlevel% neq 0 (
    echo COMPILATION FAILED!
) else (
    echo COMPILATION SUCCESSFUL!
)
pause
