plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.faenil.nettyepollandroidtest"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.faenil.nettyepollandroidtest"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        externalNativeBuild {
            cmake {
                // Netty source dirs, on separate lines just for readability
                arguments += "-DNETTY_REPO_DIR=${projectDir.parent}/netty"
                arguments += "-DNETTY-JNI-UTIL_REPO_DIR=${projectDir.parent}/netty-jni-util"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    buildFeatures {
        viewBinding = true
    }

    packaging {
        resources {
            // NOTE: THERE MIGHT BE BETTER WAYS TO HANDLE THIS WITHOUT EXCLUDING THE FILE.
            //       No time was spent researching alternatives.
            //       Potential alternatives: "pickFirsts" or "merges" properties
            //
            // As this is a repo whose solely purpose is provide an example of how to get the Netty
            // epoll native transport to build on Android, I am leaving exhaustive details about all
            // changes.
            // This one in particular is to workaround the following packaging error:
            //             6 files found with path 'META-INF/INDEX.LIST' from inputs:
            //            - io.netty:netty-transport-native-epoll:4.2.7.Final/netty-transport-native-epoll-4.2.7.Final.jar
            //            - io.netty:netty-transport-classes-epoll:4.2.7.Final/netty-transport-classes-epoll-4.2.7.Final.jar
            //            - io.netty:netty-transport-native-unix-common:4.2.7.Final/netty-transport-native-unix-common-4.2.7.Final.jar
            //            - io.netty:netty-transport:4.2.7.Final/netty-transport-4.2.7.Final.jar
            //            - io.netty:netty-buffer:4.2.7.Final/netty-buffer-4.2.7.Final.jar
            //            - io.netty:netty-resolver:4.2.7.Final/netty-resolver-4.2.7.Final.jar
            //            Adding a packaging block may help, please refer to
            //            https://developer.android.com/reference/tools/gradle-api/com/android/build/api/dsl/Packaging
            //            for more information
            excludes += "META-INF/INDEX.LIST"

            // similar to above, but this file appears to be used by Netty's Version.java, so keep one.
            // All netty jars are assumed to contain the same value as they should be using the same
            // version.
            // PLEASE CONFIRM THAT ASSUMPTION IS ACCEPTABLE FOR YOUR USE CASE.
            // If not, device a suitable alternative
            pickFirsts += "META-INF/io.netty.versions.properties"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.netty.native.epoll)
}