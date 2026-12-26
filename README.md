# WinRender

WinRender is an experimental Android graphics compatibility/rendering module for the WinLaunch ecosystem.

## Target device
- iQOO Z9 Turbo+
- MediaTek Dimensity 9300+
- ARM64
- Mali-G720 Immortalis MC12
- OpenGL ES 3.2 as the initial graphics target

## Current status
**Early scaffold — not a Minecraft renderer yet.** This repository currently establishes an Android library and CI build. It does not replace the device GPU driver, provide a Vulkan implementation, or guarantee compatibility with Minecraft 26.x.

## Direction
1. Detect available EGL/OpenGL ES capabilities at runtime.
2. Build a small, testable OpenGL ES rendering layer.
3. Add compatibility diagnostics for unsupported features and shader failures.
4. Investigate the exact renderer/plugin interface exposed by WinLaunch before attempting launcher integration.
5. Validate each change on real Mali-G720 hardware.

## Build
Open this project in Android Studio or run:

```bash
./gradlew :winrender:assembleDebug
```

The GitHub Actions workflow builds the Android library on pushes and pull requests.
