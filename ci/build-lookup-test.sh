#!/bin/sh
# Builds MobileGlues for the x86_64 emulator, without and with the patches.
set -eu
ndk=/usr/local/lib/android/sdk/ndk/27.0.12077973
mkdir -p out/patched out/unpatched
build() {
    cmake -S third_party/MobileGlues/MobileGlues-cpp -B "build-$1" -G Ninja \
        -DCMAKE_TOOLCHAIN_FILE=$ndk/build/cmake/android.toolchain.cmake \
        -DANDROID_ABI=x86_64 -DANDROID_PLATFORM=android-26 -DANDROID_STL=c++_static \
        -DCMAKE_BUILD_TYPE=Release >/dev/null
    cmake --build "build-$1" >"build-$1.log" || { tail -60 "build-$1.log"; exit 1; }
    cp "$(find "build-$1" -name libmobileglues.so | head -1)" "out/$1/"
}
./ci/prepare-mobileglues.sh --unpatched
build unpatched
for patch in patches/*.patch; do git -C third_party/MobileGlues apply "$PWD/$patch"; done
build patched
$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/x86_64-linux-android26-clang ci/lookup_test.c -o out/lookup_test -lGLESv2 -ldl
