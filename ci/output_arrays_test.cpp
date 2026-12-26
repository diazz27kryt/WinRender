// Writes a shader Mali rejects and its rewritten form, for glslangValidator.
#include "output_arrays.h"
#include <cassert>
#include <fstream>

int main() {
    const std::string shader = R"(#version 320 es
precision highp float;
precision highp int;
layout(location = 0) out highp vec4 coeffs[2];
layout(location = 2) out highp vec4 plain[1];
uniform int rank;
void main()
{
    for (int i = 0; i < 2; i++)
    {
        coeffs[i] = vec4(0.0);
    }
    plain[0] = vec4(1.0);
    if (rank > 3) return;
    coeffs[rank / 2][rank % 4] += 1.0;
}
)";
    const std::string fixed = lowerFragmentOutputArrays(shader);
    assert(fixed != shader);
    assert(fixed.find("mg_arr_plain") == std::string::npos);
    assert(lowerFragmentOutputArrays(fixed) == fixed);
    std::ofstream("broken.frag") << shader;
    std::ofstream("fixed.frag") << fixed;
}
