# WinRender

WinRender is an experimental Android renderer project for WinLaunch, initially
targeting ARM64 OpenGL ES devices such as the iQOO Z9 Turbo+ (Dimensity 9300+,
Mali-G720).

## Current development state

**0.3.0-dev**
- Android diagnostics app: reads OpenGL ES capabilities and EGL vendor/version,
  then runs an off-screen shader + framebuffer + draw + pixel-readback smoke test.
- WinLaunch V2 renderer plugin APK: packages the ARM64 MobileGlues 2.0.1 backend
  built from pinned upstream source.
- The plugin sets `SDL_OPENGL_LIBRARY` to the same MobileGlues library used by
  LWJGL and EGL, addressing a known library-resolution mismatch associated with
  the Minecraft 26.3 `glGetError mismatch` startup error.

## Important limits

This is **not a new GPU driver** and does not implement a desktop OpenGL driver
from scratch. The first plugin uses the upstream MobileGlues compatibility
backend, with a WinRender-owned V2 plugin package and launcher configuration.
It does not implement Vulkan. Minecraft 26.3/26.4 support is not guaranteed:
shader conversion, OIT, and device-specific behavior must still be verified on
the target phone.

## Build outputs

GitHub Actions runs unit tests and creates:
- `WinRender-diagnostics-debug.apk` — GPU/EGL diagnostic tool.
- `WinRender-plugin-debug.apk` — WinLaunch V2 renderer plugin for ARM64.

See the [Actions page](https://github.com/diazz27kryt/WinRender/actions) for the
latest build and artifacts.

## Backend source and licensing

The plugin build downloads MobileGlues 2.0.1 from pinned commit
`e341beb88fea57e9e4153d36efa0ba1333f77dc0` and builds it from source.
MobileGlues is licensed under LGPL-2.1; see
`THIRD_PARTY_NOTICES.md` and `THIRD_PARTY_LICENSES/MobileGlues-LICENSE.txt`.

## Next stages

1. Install the diagnostic APK and capture the actual iQOO/Mali driver report.
2. Install the plugin APK and verify WinLaunch detects its V2 metadata.
3. Test Minecraft 26.3 and inspect shader/OIT logs after the renderer loads.
4. Only then decide whether upstream backend patches are needed or a separate
   rendering path is viable.
