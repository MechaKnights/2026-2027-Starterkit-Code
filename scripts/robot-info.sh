#!/bin/bash
#
# Collects everything a Control Hub knows about what is plugged into it, and saves it in a folder
# on this computer. No internet is needed.
#
# How to use:
#   1. Power on the robot.
#   2. Connect this computer to the Control Hub, either with a USB-C cable, or by joining the
#      Control Hub's Wi-Fi network.
#   3. Run:   /path/to/2026-2027-Starterkit-Code/scripts/robot-info.sh
#      Optional: give the robot a label, for example:   robot-info.sh mecanum
#
# Results go in robot-info/<label>-<date>/ at the top of the project. Open SUMMARY.txt first.
# The script only reads from the robot. It changes nothing on it.

set -u

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LABEL="${1:-robot}"
OUT_DIR="$PROJECT_DIR/robot-info/$LABEL-$(date +%Y-%m-%d-%H%M%S)"
HUB_WIFI_ADDRESS="192.168.43.1:5555"
APP_PACKAGE="com.qualcomm.ftcrobotcontroller"

# ---- Find adb ----
ADB=""
for candidate in \
    "$HOME/Library/Android/sdk/platform-tools/adb" \
    "${ANDROID_HOME:-/nonexistent}/platform-tools/adb" \
    "$(command -v adb 2>/dev/null)"; do
    if [ -n "$candidate" ] && [ -x "$candidate" ]; then
        ADB="$candidate"
        break
    fi
done
if [ -z "$ADB" ]; then
    echo "Could not find adb. Install Android Studio, or its platform-tools, and run this again."
    exit 1
fi

# ---- Find the Control Hub ----
connected_device() {
    "$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }'
}

DEVICE="$(connected_device)"
if [ -z "$DEVICE" ]; then
    echo "No robot on USB. Trying the Control Hub's Wi-Fi address ($HUB_WIFI_ADDRESS)..."
    "$ADB" connect "$HUB_WIFI_ADDRESS" >/dev/null 2>&1
    sleep 2
    DEVICE="$(connected_device)"
fi
if [ -z "$DEVICE" ]; then
    echo
    echo "Could not reach a Control Hub. Check that:"
    echo "  - the robot is powered on and the hub's light is green,"
    echo "  - the USB-C cable carries data (some only charge), OR"
    echo "  - this computer has joined the Control Hub's Wi-Fi network."
    echo "If REV Hardware Client is open and holding the connection, close it and try again."
    exit 1
fi

run() { "$ADB" -s "$DEVICE" "$@"; }

mkdir -p "$OUT_DIR/configs"
echo "Connected to $DEVICE. Saving to:"
echo "  $OUT_DIR"

# ---- Hub details ----
{
    echo "serial:        $(run shell getprop ro.serialno | tr -d '\r')"
    echo "model:         $(run shell getprop ro.product.model | tr -d '\r')"
    echo "android:       $(run shell getprop ro.build.version.release | tr -d '\r')"
    echo "hub OS:        $(run shell getprop ro.controlhub.os.version | tr -d '\r')"
    echo "robot app:     $(run shell dumpsys package "$APP_PACKAGE" | grep -m1 versionName | tr -d ' \r')"
} > "$OUT_DIR/hub.txt" 2>/dev/null

# ---- Robot configuration files (one per saved configuration) ----
# Names can contain spaces ("bio buzz.xml"), so read them one line at a time.
run shell 'ls /sdcard/FIRST/' 2>/dev/null | tr -d '\r' | grep '\.xml$' | while IFS= read -r config_name; do
    run pull "/sdcard/FIRST/$config_name" "$OUT_DIR/configs/$config_name" </dev/null >/dev/null 2>&1
done

# ---- Which configuration is active (best effort: this needs the debug build of the app) ----
run shell "run-as $APP_PACKAGE cat shared_prefs/${APP_PACKAGE}_preferences.xml" \
    > "$OUT_DIR/app-preferences.xml" 2>/dev/null
if ! grep -q "<map" "$OUT_DIR/app-preferences.xml" 2>/dev/null; then
    rm -f "$OUT_DIR/app-preferences.xml"
fi

# ---- Saved calibration and the robot's own log ----
run pull /sdcard/FIRST/TeamCalibration.txt "$OUT_DIR/" >/dev/null 2>&1
run pull /sdcard/robotControllerLog.txt "$OUT_DIR/" >/dev/null 2>&1
run shell 'ls -la /sdcard/FIRST/' > "$OUT_DIR/FIRST-folder-listing.txt" 2>/dev/null

# ---- Human-readable summary ----
SUMMARY="$OUT_DIR/SUMMARY.txt"
{
    echo "Robot info for '$LABEL', collected $(date '+%Y-%m-%d %H:%M')"
    echo
    echo "== Control Hub =="
    cat "$OUT_DIR/hub.txt"
    echo
} > "$SUMMARY"

if command -v python3 >/dev/null 2>&1; then
    python3 - "$OUT_DIR" >> "$SUMMARY" <<'PYTHON'
import glob, os, re, sys
import xml.etree.ElementTree as ET

out_dir = sys.argv[1]

# The active configuration name is stored by the robot app. Fall back to the robot's log.
active = None
prefs = os.path.join(out_dir, "app-preferences.xml")
if os.path.exists(prefs):
    match = re.search(r"pref_hardware_config_filename.*?name&quot;:&quot;(.*?)&quot;",
                      open(prefs, errors="replace").read(), re.S)
    if match:
        active = match.group(1)
log = os.path.join(out_dir, "robotControllerLog.txt")
if active is None and os.path.exists(log):
    for line in open(log, errors="replace"):
        match = re.search(r"active config(?:uration)?\D*?[\"'(=: ]+([\w .-]+?)[\"')\s]*$", line, re.I)
        if match:
            active = match.group(1).strip()

configs = sorted(glob.glob(os.path.join(out_dir, "configs", "*.xml")))
# Only trust a name that matches one of the files we actually pulled.
if active not in [os.path.splitext(os.path.basename(c))[0] for c in configs]:
    active = None
print("== Active configuration ==")
print(active if active else "Could not tell. On the Driver Station it is the name shown at the top right.")
print()
if not configs:
    print("No configuration files were found on the hub.")
    print("Make one on the Driver Station: menu > Configure Robot > New > Scan > Save.")

for path in configs:
    name = os.path.splitext(os.path.basename(path))[0]
    marker = "   <-- ACTIVE" if active and name == active else ""
    print("== Configuration: %s%s ==" % (name, marker))
    try:
        root = ET.parse(path).getroot()
    except ET.ParseError as error:
        print("  Could not read this file: %s" % error)
        print()
        continue

    def walk(element, depth):
        for child in element:
            attrs = child.attrib
            where = []
            if "port" in attrs:
                where.append("port " + attrs["port"])
            if "bus" in attrs:
                where.append("bus " + attrs["bus"])
            if "serialNumber" in attrs:
                where.append("serial " + attrs["serialNumber"])
            print("%s%-34s name=%-24s %s" % ("  " * depth, child.tag,
                                             '"%s"' % attrs.get("name", ""), ", ".join(where)))
            walk(child, depth + 1)

    walk(root, 1)
    print()
PYTHON
else
    echo "python3 is not installed, so there is no summary table. The raw files are in configs/." >> "$SUMMARY"
fi

echo
cat "$SUMMARY"
echo
echo "Saved in: $OUT_DIR"
