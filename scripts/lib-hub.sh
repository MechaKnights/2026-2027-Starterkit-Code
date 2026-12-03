# Shared by the robot scripts: finds adb and picks the right device.
# Use it with:   source "$(dirname "${BASH_SOURCE[0]}")/lib-hub.sh"

HUB_WIFI_ADDRESS="192.168.43.1:5555"

ADB="$HOME/Library/Android/sdk/platform-tools/adb"
[ -x "$ADB" ] || ADB="${ANDROID_HOME:-/nonexistent}/platform-tools/adb"
[ -x "$ADB" ] || ADB="$(command -v adb 2>/dev/null)"
if [ -z "$ADB" ] || [ ! -x "$ADB" ]; then
    echo "Could not find adb. Install Android Studio and run this again."
    exit 1
fi

# Prints "<serial><TAB><model>" for every device adb can talk to.
list_devices() {
    "$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1 }' | while IFS= read -r serial; do
        model="$("$ADB" -s "$serial" shell getprop ro.product.model </dev/null 2>/dev/null | tr -d '\r')"
        printf '%s\t%s\n' "$serial" "$model"
    done
}

# Sets DEVICE to the first connected device whose model contains the given words
# ("Control Hub" or "Driver Hub"). Leaves it empty if there is none.
pick_device() {
    DEVICE="$(list_devices | awk -F '\t' -v want="$1" 'index($2, want) { print $1; exit }')"
}

# Sets DEVICE to a connected Control Hub, trying its Wi-Fi address if none is on USB.
# Exits with a plain explanation if there is none, and never settles for a Driver Hub.
require_control_hub() {
    pick_device "Control Hub"
    if [ -z "$DEVICE" ]; then
        echo "Looking for the Control Hub on its Wi-Fi (this can take a minute)..."
        "$ADB" disconnect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1
        "$ADB" connect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1
        sleep 2
        pick_device "Control Hub"
    fi
    if [ -z "$DEVICE" ]; then
        echo
        echo "Could not reach a Control Hub."
        others="$(list_devices)"
        if [ -n "$others" ]; then
            echo "This computer is connected to something else instead:"
            echo "$others" | awk -F '\t' '{ print "  - " $2 " (" $1 ")" }'
            echo "The Driver Hub is the handheld screen. The robot app does not go on it."
        fi
        echo "Check that the robot is on, and that this computer has joined the Control Hub's Wi-Fi"
        echo "network or is plugged into the Control Hub (the box on the robot) with a USB cable."
        echo "Close REV Hardware Client if it is open."
        exit 1
    fi
}
