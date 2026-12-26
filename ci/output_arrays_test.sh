#!/bin/sh
set -eu
src=$PWD
dir=$(mktemp -d)
g++ -std=c++17 -I third_party/MobileGlues/MobileGlues-cpp/gl/glsl ci/output_arrays_test.cpp -o "$dir/test"
cd "$dir"
./test
if glslangValidator broken.frag; then echo "validator accepted the broken shader"; exit 1; fi
glslangValidator fixed.frag
cat fixed.frag
echo "output array rewrite OK in $src"
