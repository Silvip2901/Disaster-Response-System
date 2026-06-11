@echo off
echo ============================================
echo DRS-Enhanced - Running JUnit Tests (JUnit 5)
echo ============================================

cd /d %~dp0

set PATH_TO_FX=%~dp0openjfx-25.0.3_windows-x64_bin-sdk\javafx-sdk-25.0.3\lib
set MYSQL_JAR=%~dp0lib\mysql-connector-j-8.4.0.jar
set JUNIT_JAR=%~dp0lib\junit-platform-console-standalone-1.10.2.jar

echo Compiling test sources...

javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml ^
-cp "out;%JUNIT_JAR%;%MYSQL_JAR%" ^
-d out ^
src\test\java\drs\model\UserTest.java ^
src\test\java\drs\model\DisasterReportTest.java ^
src\test\java\drs\model\ShelterTest.java ^
src\test\java\drs\model\ResourceRequestTest.java ^
src\test\java\drs\server\SecurityUtilTest.java

if %errorlevel% neq 0 (
    echo TEST COMPILATION FAILED!
    pause
    exit /b
)

echo Running tests...

java --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml ^
-cp "out;%JUNIT_JAR%;%MYSQL_JAR%" ^
org.junit.platform.console.ConsoleLauncher --scan-classpath

pause
