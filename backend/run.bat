@echo off
echo Compiling Backend...
if not exist "bin" mkdir bin
javac -d bin src/com/exam/model/*.java src/com/exam/service/*.java src/com/exam/Main.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful. Starting Java Backend Server...
java -cp bin com.exam.Main
pause
