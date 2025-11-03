@echo off
cls
echo ========================================
echo Loan Management System
echo ========================================
echo.

set MYSQL_JAR=lib\mysql-connector-j-9.4.0.jar

if not exist %MYSQL_JAR% (
    echo ERROR: MySQL Connector JAR not found!
    echo Expected location: %MYSQL_JAR%
    pause
    exit /b 1
)

echo MySQL JAR found: %MYSQL_JAR%
echo.

if not exist bin mkdir bin

echo Compiling Java files...
javac -cp ".;%MYSQL_JAR%" -d bin src\database\*.java src\models\*.java src\views\*.java src\Main.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)

echo Compilation successful!
echo.
echo Starting application...
echo ========================================
java -cp ".;bin;%MYSQL_JAR%" Main
pause
