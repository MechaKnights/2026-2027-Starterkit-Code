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
    "$ADB" devices 2>/dev/null | awk 'NR > 1 && $2 == "device" { print $1 }' | while IFS= read -r serial; do
        model="$("$ADB" -s "$serial" shell getprop ro.product.model </dev/null 2>/dev/null | tr -d '\r')"
        printf '%s\t%s\n' "$serial" "$model"
    done
}

# Sets DEVICE to the first connected device whose model contains the given words
# ("Control Hub" or "Driver Hub"). Leaves it empty if there is none.
pick_device() {
    DEVICE="$(list_devices | awk -F '\t' -v want="$1" 'index($2, want) { print $1; exit }')"
}

# True when this computer has an address on the Control Hub's Wi-Fi network (192.168.43.x).
on_hub_wifi() {
    local hub_ip="${HUB_WIFI_ADDRESS%%:*}"
    ifconfig 2>/dev/null | grep -q "inet ${hub_ip%.*}\\."
}

# Tries to connect to the hub over Wi-Fi, giving up after 8 seconds instead of hanging.
connect_with_limit() {
    "$ADB" connect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1 &
    local pid=$! waited=0
    while kill -0 "$pid" 2>/dev/null && [ "$waited" -lt 8 ]; do
        sleep 1
        waited=$((waited + 1))
    done
    kill "$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
}

# REV Hardware Client keeps trying to connect to the hub itself, which leaves our connection
# "offline". Quit it (it can be reopened afterwards), then restart adb so nothing stale is left.
quit_rev_hardware_client() {
    pgrep -f "REV Hardware Client" >/dev/null 2>&1 || return 0
    echo "Quitting REV Hardware Client, because it blocks this script from reaching the Control Hub..."
    osascript -e 'tell application "REV Hardware Client 2" to quit' >/dev/null 2>&1
    local waited=0
    while pgrep -f "REV Hardware Client" >/dev/null 2>&1 && [ "$waited" -lt 10 ]; do
        sleep 1
        waited=$((waited + 1))
    done
    if pgrep -f "REV Hardware Client" >/dev/null 2>&1; then
        pkill -f "REV Hardware Client" >/dev/null 2>&1
        sleep 1
    fi
    if pgrep -f "REV Hardware Client" >/dev/null 2>&1; then
        echo "Could not quit REV Hardware Client. Quit it yourself (Command+Q) and run this again."
        exit 1
    fi
    "$ADB" kill-server >/dev/null 2>&1
}

# Sets DEVICE to a connected Control Hub, trying its Wi-Fi address if none is on USB.
# Exits with a plain explanation if there is none, and never settles for a Driver Hub.
require_control_hub() {
    pick_device "Control Hub"
    if [ -z "$DEVICE" ]; then
        quit_rev_hardware_client
        echo "Looking for the Control Hub on its Wi-Fi (up to 40 seconds)..."
        # A connection left over from an earlier visit shows as "offline" and blocks a new one,
        # and the hub can take a while to answer, so clear it and try several times.
        if on_hub_wifi; then
            # Both loads that worked started from a freshly started adb, so always start fresh.
            "$ADB" kill-server >/dev/null 2>&1
            for attempt in 1 2 3; do
                "$ADB" disconnect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1
                connect_with_limit
                # The hub can show as "offline" for a few seconds after connecting. Give it time.
                for wait_second in 1 2 3 4 5 6 7 8 9 10; do
                    sleep 1
                    pick_device "Control Hub"
                    [ -n "$DEVICE" ] && break 2
                done
                "$ADB" kill-server >/dev/null 2>&1
            done
        fi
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
        hub_ip="${HUB_WIFI_ADDRESS%%:*}"
        if ! on_hub_wifi; then
            echo "This computer is NOT on the Control Hub's Wi-Fi right now."
            echo "Join the robot's Wi-Fi network (its name is on the Driver Station's Program and"
            echo "Manage screen), wait until the Wi-Fi icon stops searching, and run this again."
            echo "If the Mac keeps hopping back to another network, turn that network's Auto-Join off."
        elif ! ping -c 1 -t 3 "$hub_ip" >/dev/null 2>&1; then
            echo "This computer is on the Control Hub's Wi-Fi, but the hub is not answering."
            echo "Wait until the hub's light is solid green (about a minute after power on), then run this again."
        else
            echo "The Control Hub is answering on Wi-Fi but would not let this computer in."
            if [ -n "${APK:-}" ] && [ -f "${APK:-}" ]; then
                echo
                echo "LOAD IT THROUGH THE WEB BROWSER INSTEAD (this does not need the blocked connection):"
                echo "  1. A browser page is opening at http://$hub_ip:8080 . Click \"Manage\" at the top."
                echo "  2. Scroll to \"Update Robot Controller App\" and click \"Select App...\"."
                echo "  3. Choose this file (a Finder window is opening with it selected):"
                echo "       $APK"
                echo "  4. Click \"Update\" and wait for the robot to restart (about a minute)."
                echo
                open "http://$hub_ip:8080" >/dev/null 2>&1
                open -R "$APK" >/dev/null 2>&1
                echo "Or: turn the robot off and on, wait for the hub's light to turn green, and run this again."
            else
                echo "Turn the robot off and on, wait for the hub's light to turn green, and run this again."
            fi
        fi
        echo "A USB cable from this computer to the Control Hub (the box on the robot) also works."
        # Save what this computer could see, so it can be looked at later when back online.
        report_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/robot-info"
        report="$report_dir/connect-failure-$(date +%Y-%m-%d-%H%M%S).txt"
        mkdir -p "$report_dir"
        {
            echo "== $(date) =="
            echo "== network addresses =="; ifconfig 2>/dev/null | grep -E "^[a-z0-9]+:|inet "
            echo "== ping $hub_ip =="; ping -c 2 -t 3 "$hub_ip" 2>&1 | tail -3
            echo "== adb devices =="; "$ADB" devices -l 2>&1
        } > "$report" 2>&1
        echo
        echo "Details saved in: $report"
        exit 1
    fi
}
