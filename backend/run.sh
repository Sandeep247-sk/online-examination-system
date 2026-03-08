#!/bin/bash
echo "Compiling Backend..."
mkdir -p bin
javac -d bin src/com/exam/model/*.java src/com/exam/service/*.java src/com/exam/Main.java

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Compilation successful. Starting Java Backend Server..."
java -cp bin com.exam.Main
