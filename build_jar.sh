#!/bin/bash

# Setup Paths
JAVAC_CMD="/usr/lib/jvm/java-25-openjdk/bin/javac"
JAR_CMD="/usr/lib/jvm/java-25-openjdk/bin/jar"

echo "======================================"
echo "    TimeManager Kernel Compiler       "
echo "======================================"

echo ">> Compiling Java sources..."
mkdir -p target/classes
find src/main/java -name "*.java" > target/sources.txt
"$JAVAC_CMD" -d target/classes @target/sources.txt
if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi

echo ">> Packaging Executable JAR..."
"$JAR_CMD" cfe target/TimeManager.jar main.MainApp -C target/classes .

echo "✅ Build complete! Universal Executable Output: target/TimeManager.jar"
echo "Run using: /usr/lib/jvm/java-25-openjdk/bin/java -jar target/TimeManager.jar"
