#!/bin/bash
#
# Removes the robot app and the "mecanum" configuration from a DRIVER HUB (the handheld screen),
# where they were loaded by mistake. It refuses to run on anything that is not a Driver Hub,
# and it does not touch the Driver Station app.
#
#   1. Plug the Driver Hub into this computer with a USB cable.
#   2. Run:   /path/to/2026-2027-Starterkit-Code/scripts/driver-hub-cleanup.sh

set -u
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$PROJECT_DIR/scripts/lib-hub.sh"

pick_device "Driver Hub"
if [ -z "$DEVICE" ]; then
    echo "No Driver Hub is connected. Plug it into this computer with a USB cable and try again."
    exit 1
fi
echo "Cleaning up Driver Hub $DEVICE..."

if "$ADB" -s "$DEVICE" shell pm list packages | tr -d '\r' | grep -qx "package:com.qualcomm.ftcrobotcontroller"; then
    "$ADB" -s "$DEVICE" uninstall com.qualcomm.ftcrobotcontroller
else
    echo "The robot app is not on it."
fi
"$ADB" -s "$DEVICE" shell rm -f /sdcard/FIRST/mecanum.xml
echo "Done. The Driver Station app is untouched."
