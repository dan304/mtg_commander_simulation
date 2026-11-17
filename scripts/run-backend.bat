@echo off
echo Starting Spring Boot Backend...
cd /d "%~dp0.."
call mvn -pl webapp -am -DskipTests package
if errorlevel 1 exit /b %errorlevel%
java -jar webapp\target\webapp-0.0.1-SNAPSHOT.jar