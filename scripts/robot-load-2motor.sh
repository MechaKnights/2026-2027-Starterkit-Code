#!/bin/bash
#
# Loads the 2-motor robot. No internet is needed.
#
#   1. Power on the 2-motor robot and connect this computer to its Control Hub (USB-C cable, or
#      join that Control Hub's Wi-Fi network).
#   2. Run:   /path/to/2026-2027-Starterkit-Code/scripts/robot-load-2motor.sh
#
# It installs the 2-motor app from dist/. The robot's configuration is left alone.
# Make sure it is the 2-motor robot you are connected to: this app does not drive the mecanum robot.

set -u

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APK="$PROJECT_DIR/dist/TeamCode-2motor-debug.apk"

if [ ! -f "$APK" ]; then
    echo "The 2-motor app has not been built yet: $APK"
    exit 1
fi

source "$PROJECT_DIR/scripts/lib-hub.sh"
require_control_hub
echo "Connected to $DEVICE."

echo "Installing the 2-motor app (about a minute)..."
if ! "$ADB" -s "$DEVICE" install -r "$APK"; then
    echo "The app did not install."
    exit 1
fi

echo
echo "DONE. On the Driver Station, the autonomous list now has \"Hive Up\" and \"Hive Down\"."
