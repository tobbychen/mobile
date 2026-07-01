#!/bin/bash
# Android Development Environment Setup
# Run: source env_setup.sh

# Android SDK Configuration
export ANDROID_HOME=/home/tobby/android-sdk
export ANDROID_SDK_ROOT=/home/tobby/android-sdk
export ANDROID_SDK_HOME=/home/tobby/android-sdk

# Add SDK tools to PATH
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/build-tools/34.0.0

# Gradle Configuration (via SDKMAN)
export SDKMAN_DIR="/home/tobby/.sdkman"
source "$SDKMAN_DIR/bin/sdkman-init.sh"

# Java Configuration
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64

# Maven/Gradle cache
export GRADLE_USER_HOME=/home/tobby/.gradle
export M2_HOME=/home/tobby/.m2

# Create local.properties for Android projects
if [ -f "$ANDROID_HOME/platforms/android-34/android.jar" ]; then
    echo "sdk.dir=$ANDROID_HOME" > "$ANDROID_SDK_ROOT/local.properties" 2>/dev/null
fi

echo "Android Development Environment configured:"
echo "  ANDROID_HOME: $ANDROID_HOME"
echo "  JAVA_HOME: $JAVA_HOME"
echo "  Gradle: $(gradle -v 2>/dev/null | head -1)"
echo "  Android SDK: $(adb version 2>/dev/null | head -1)"