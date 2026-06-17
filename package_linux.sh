#!/bin/bash
# Builds a native Linux application package using jpackage

# Ensure target/TimeManager.jar exists
if [ ! -f "target/TimeManager.jar" ]; then
    echo ">> TimeManager.jar not found! Running build_jar.sh first..."
    chmod +x build_jar.sh
    ./build_jar.sh
fi

JPACKAGE_CMD="/usr/lib/jvm/java-25-openjdk/bin/jpackage"

echo ">> Packing Linux Native AppImage..."
mkdir -p native_build

"$JPACKAGE_CMD" \
  --type app-image \
  --name TimeManager \
  --input target \
  --main-jar TimeManager.jar \
  --dest native_build

echo "✅ Linux packaging complete! Find your standalone app in native_build/TimeManager"
