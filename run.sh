#!/bin/bash
# 自动编译并运行智能学习时间管理平台

# 设定可用的 Java 运行和编译环境路径（系统默认 java 损坏）
JAVA_CMD="/usr/lib/jvm/java-25-openjdk/bin/java"
JAVAC_CMD="/usr/lib/jvm/java-25-openjdk/bin/javac"

# 编译输出目录
BIN_DIR="target/classes"
mkdir -p "$BIN_DIR"

# 查找所有 Java 源文件并进行编译
find src/main/java -name "*.java" > target/sources.txt
"$JAVAC_CMD" -d "$BIN_DIR" @target/sources.txt

if [ $? -eq 0 ]; then
    # 运行编译后的字节码程序
    exec "$JAVA_CMD" -Xmx512M -cp "$BIN_DIR" main.MainApp "$@"
else
    echo "编译失败，请检查源码！"
    exit 1
fi
