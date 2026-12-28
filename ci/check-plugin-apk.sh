#!/bin/sh
# The APK must carry the ARM64 library and a V2 config that is still valid JSON.
set -eu
apk=plugin/build/outputs/apk/debug/plugin-debug.apk
unzip -l "$apk" | grep -q 'lib/arm64-v8a/libmobileglues.so'
aapt2=$(ls /usr/local/lib/android/sdk/build-tools/*/aapt2 | tail -1)
"$aapt2" dump resources "$apk" | grep -A2 'string/winrender_v2_config'
"$aapt2" dump resources "$apk" | grep -A2 'string/winrender_v2_config' \
    | python3 -I -c 'import json,sys; t=sys.stdin.read(); s=t[t.index("{"):t.rindex("}")+1]; c=json.loads(s); assert c["rendererGLPath"]=="**|libmobileglues.so"; print("V2 config OK")'
"$aapt2" dump xmltree --file AndroidManifest.xml "$apk" | grep -q fclPlugin_V2

# The native renderer must be an optimised build.
ninja=$(find plugin/.cxx -name build.ninja -path '*arm64-v8a*' | head -1)
grep -q -- ' -O3\| -O2' "$ninja"
if grep -q -- ' -O0' "$ninja"; then echo "renderer built without optimisation"; exit 1; fi
echo "native optimisation OK"
