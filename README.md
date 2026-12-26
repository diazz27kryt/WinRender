# WinRender

WinRender is an experimental Android graphics project for the WinLaunch ecosystem, initially targeting OpenGL ES devices such as the iQOO Z9 Turbo+ (Dimensity 9300+, Mali-G720).

## Current status

**0.2.0-dev: diagnostics foundation.** The repository contains:
- An Android library that inspects the active OpenGL ES context, limits, and extension flags.
- An off-screen GLES smoke test that compiles and links shaders, creates a framebuffer, draws a triangle, and reads back a pixel.
- A small diagnostics APK that displays and shares the device report.
- Unit tests for parsing desktop OpenGL and OpenGL ES driver version strings.

This is not yet a Minecraft renderer and must not be selected as one. It does not replace the GPU driver, implement Vulkan, or provide the desktop OpenGL ABI expected by Minecraft's LWJGL runtime.

## WinLaunch integration research

WinLaunch exposes a V2 renderer APK plugin contract through the fclPlugin_V2 application metadata key and a RendererConfig resource. The launcher resolves native library paths from the plugin APK's nativeLibraryDir. A usable renderer therefore needs real ARM64 native GL/EGL libraries and a compatible renderer backend identifier; a Kotlin diagnostics library alone cannot satisfy that contract.

## Build

    gradle :winrender:testDebugUnitTest
    gradle :diagnostics:assembleDebug

GitHub Actions runs the unit tests, builds the diagnostics APK, and uploads WinRender-diagnostics-debug as a build artifact.

## Next engineering stages

1. Collect a real capability report from the target phone.
2. Add feature-specific shader and framebuffer tests based on the reported driver behavior.
3. Select and implement a viable native OpenGL compatibility backend.
4. Package a V2 renderer plugin APK only after its native libraries and renderer ABI are real and tested.
5. Validate Minecraft version compatibility on-device; never infer it from GLES version alone.
