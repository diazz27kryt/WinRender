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
# The native renderer must be an optimised, stripped build (a debug build makes the
# shader translators run unoptimised and causes stutter).
tmp=$(mktemp -d)
unzip -q -o "$apk" lib/arm64-v8a/libmobileglues.so -d "$tmp"
readelf=$(ls /usr/local/lib/android/sdk/ndk/*/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf | tail -1)
if "$readelf" -S "$tmp/lib/arm64-v8a/libmobileglues.so" | grep -q '\.debug_info'; then
    echo "libmobileglues.so still has debug info (not a Release build)"; exit 1
fi
ls -l "$tmp/lib/arm64-v8a/libmobileglues.so"
echo "Native build is stripped/optimised"
