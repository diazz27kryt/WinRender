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
        versionCode = 3
        versionName = "0.3.0-dev"

        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        externalNativeBuild {
            cmake {
                arguments += listOf("-DANDROID_STL=c++_static")
                cppFlags += listOf("-std=c++20")
            }
        }

        resValue("string", "winrender_v2_config", rendererPluginConfig)
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
            targets += listOf("mobileglues")
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
