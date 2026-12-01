#!/bin/bash
#
# Loads the mecanum robot in one go. No internet is needed.
#
#   1. Power on the robot and connect this computer to its Control Hub (USB-C cable, or join
#      the Control Hub's Wi-Fi network). Close REV Hardware Client.
#   2. Run:   /path/to/2026-2027-Starterkit-Code/scripts/robot-load-mecanum.sh
#
# What it does to the robot:
#   - Adds a robot configuration named "mecanum" (docs/robot-configs/mecanum.xml).
#     Configurations already on the robot are left alone.
#   - Installs the mecanum app from dist/.
# Then it saves a fresh copy of the robot's info in robot-info/.
#
# Afterwards, on the Driver Station: menu > Configure Robot > "mecanum" > Activate, then press
# back until the robot restarts.

set -u

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ADB="$HOME/Library/Android/sdk/platform-tools/adb"
[ -x "$ADB" ] || ADB="$(command -v adb 2>/dev/null)"
APK="$PROJECT_DIR/dist/TeamCode-mecanum-debug.apk"
CONFIG="$PROJECT_DIR/docs/robot-configs/mecanum.xml"
HUB_WIFI_ADDRESS="192.168.43.1:5555"

if [ -z "$ADB" ] || [ ! -x "$ADB" ]; then
    echo "Could not find adb. Install Android Studio and run this again."
    exit 1
fi
if [ ! -f "$APK" ]; then
    echo "The mecanum app has not been built yet: $APK"
    exit 1
fi

connected_device() {
    "$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }'
}

DEVICE="$(connected_device)"
if [ -z "$DEVICE" ]; then
    # Clear any stale Wi-Fi connection ("device offline") before trying again.
    echo "Looking for the Control Hub (this can take a minute if it is not reachable)..."
    "$ADB" disconnect >/dev/null 2>&1
    "$ADB" connect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1
    sleep 2
    DEVICE="$(connected_device)"
fi
if [ -z "$DEVICE" ]; then
    echo "Could not reach the Control Hub."
    echo "Check that the robot is on and that this computer is on the Control Hub's Wi-Fi network,"
    echo "or connected to it with a USB-C cable. Close REV Hardware Client if it is open."
    exit 1
fi
echo "Connected to $DEVICE."

echo "Adding the \"mecanum\" robot configuration..."
if ! "$ADB" -s "$DEVICE" push "$CONFIG" "/sdcard/FIRST/mecanum.xml" >/dev/null; then
    echo "Could not copy the configuration to the robot."
    exit 1
fi

echo "Installing the mecanum app (about a minute)..."
if ! "$ADB" -s "$DEVICE" install -r "$APK"; then
    echo "The app did not install."
    exit 1
fi

echo
echo "Saving the robot's info..."
"$PROJECT_DIR/scripts/robot-info.sh" mecanum >/dev/null 2>&1 \
    && echo "Saved in $PROJECT_DIR/robot-info/" \
    || echo "Could not save the robot's info. The app and configuration are still loaded."

echo
echo "DONE. Now on the Driver Station:"
echo "  1. Menu (three dots) > Configure Robot."
echo "  2. Tap \"mecanum\", then Activate."
echo "  3. Press back until the robot restarts. The top of the screen should say \"mecanum\"."
echo "  4. Put the wheels off the ground and run \"Check: Motor Directions\"."
