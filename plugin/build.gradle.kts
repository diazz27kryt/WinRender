plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val rendererPluginConfig = """
    {"displayName":"WinRender","rendererId":"opengles3_mobileglues","rendererGLPath":"**|libmobileglues.so","rendererEGLPath":"**|libmobileglues.so","dlopenLibPaths":[],"env":[{"type":"NormalEnv","key":"LIBGL_ES","value":"3"},{"type":"NormalEnv","key":"LIBGL_EGL","value":"libmobileglues.so"},{"type":"NormalEnv","key":"SDL_OPENGL_LIBRARY","value":"**|libmobileglues.so"}],"minMCVer":null,"maxMCVer":null}
""".trimIndent().replace("\n", "")

android {
    namespace = "com.winlaunch.winrender.plugin"
    compileSdk = 35
    ndkVersion = "27.0.12077973"

    defaultConfig {
        applicationId = "com.winlaunch.winrender.plugin"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "0.4.2-dev"

        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        externalNativeBuild {
            cmake {
                // The APK is a debug build, but the renderer must not be: AGP would pass
                // CMAKE_BUILD_TYPE=Debug, which drops ThinLTO/NDEBUG and builds glslang and
                // SPIRV-Cross (the shader translators) unoptimised. Force Release for native code.
                arguments += listOf(
                    "-DANDROID_STL=c++_static",
                    "-DCMAKE_BUILD_TYPE=Release",
                    "-DANDROID_ARM_NEON=TRUE",
                    "-DCMAKE_SHARED_LINKER_FLAGS=-Wl,-s"
                )
                cppFlags += listOf("-std=c++20", "-O3", "-DNDEBUG")
                cFlags += listOf("-O3", "-DNDEBUG")
            }
        }

        // aapt strips bare quotes from string resources, which would break the JSON.
        resValue("string", "winrender_v2_config", rendererPluginConfig.replace("\"", "\\\""))
    }

    externalNativeBuild {
        cmake {
            // MobileGlues expects to be the top-level CMake project.
            path = rootProject.file("third_party/MobileGlues/MobileGlues-cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
