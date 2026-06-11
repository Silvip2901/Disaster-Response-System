@echo off
echo ========================================
echo DRS-Enhanced - Starting Server
echo ========================================
echo Make sure the MySQL service is running and
echo DB_USER / DB_PASSWORD in DatabaseManager.java
echo match your local MySQL installation.
echo.

cd /d %~dp0

set MYSQL_JAR=%~dp0lib\mysql-connector-j-8.4.0.jar

java -cp "out;%MYSQL_JAR%" drs.server.DRSServer

pause
