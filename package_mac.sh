#!/bin/bash
# Builds a native Mac APP package using jpackage
# Ensure you have JDK 14+ installed and available in your PATH

if [ ! -f "target/TimeManager.jar" ]; then
    echo ">> TimeManager.jar not found! Running build_jar.sh first..."
    chmod +x build_jar.sh
    ./build_jar.sh
fi

echo ">> Packing macOS Native AppBundle..."
mkdir -p native_build

jpackage \
  --type app-image \
  --name TimeManager \
  --input target \
  --main-jar TimeManager.jar \
  --dest native_build

echo "✅ macOS packaging complete! Find your standalone app in native_build/TimeManager.app"
