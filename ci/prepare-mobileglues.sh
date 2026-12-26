#!/bin/sh
# Fetches the pinned MobileGlues source and applies the WinRender patches.
set -eu
dir=third_party/MobileGlues
git clone -q https://github.com/MobileGL-Dev/MobileGlues.git "$dir"
git -C "$dir" checkout -q e341beb88fea57e9e4153d36efa0ba1333f77dc0
git -C "$dir" submodule update -q --init --recursive --depth 1
if [ "${1:-}" != "--unpatched" ]; then
    for patch in patches/*.patch; do git -C "$dir" apply "$PWD/$patch"; done
fi
