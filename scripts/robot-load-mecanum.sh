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
APK="$PROJECT_DIR/dist/TeamCode-mecanum-debug.apk"
CONFIG="$PROJECT_DIR/docs/robot-configs/mecanum.xml"

if [ ! -f "$APK" ]; then
    echo "The mecanum app has not been built yet: $APK"
    exit 1
fi

source "$PROJECT_DIR/scripts/lib-hub.sh"
require_control_hub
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
