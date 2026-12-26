#!/bin/sh
# Runs inside android-emulator-runner. $1 = directory with test binaries.
set -u
adb push "$1" /data/local/tmp/wr >/dev/null
adb shell chmod 755 /data/local/tmp/wr/lookup_test
run() { adb shell "cd /data/local/tmp/wr && LD_LIBRARY_PATH=/data/local/tmp/wr/$1 ./lookup_test"; }
echo "== unpatched MobileGlues (expected to disagree)"
run unpatched; before=$?
echo "== patched WinRender build"
run patched; after=$?
echo "unpatched=$before patched=$after"
exit $after
