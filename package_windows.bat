@echo off
REM Builds a native Windows EXE package using jpackage
REM Ensure you have JDK 14+ installed and added to PATH

IF NOT EXIST "target\TimeManager.jar" (
    echo ">> TimeManager.jar not found! Please run build_jar.sh or manually compile the jar first."
    exit /b 1
)

echo ">> Packing Windows Native EXE..."
if not exist "native_build" mkdir native_build

jpackage ^
  --type exe ^
  --win-console ^
  --name TimeManager ^
  --input target ^
  --main-jar TimeManager.jar ^
  --dest native_build

echo "✅ Windows packaging complete! Check native_build for the installer."
pause
