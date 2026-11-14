@echo off
REM Script to run ng serve and capture output in Windows

cd /d G:\project-mtg-commander-simulator\frontend\src\main\frontend

echo Starting Angular development server on port 4201...
echo ===============================================

REM Run ng serve and redirect output to file
ng serve --port 4201 > angular-serve-feedback.txt 2>&1

echo.
echo Output has been written to angular-serve-feedback.txt
pause