# For more information about using CMake with Android Studio, read the
# documentation: https://d.android.com/studio/projects/add-native-code.html.
# For more examples on how to use CMake, see https://github.com/android/ndk-samples.

# Sets the minimum CMake version required for this project.
cmake_minimum_required(VERSION 3.22.1)

# Declares the project name. The project name can be accessed via ${ PROJECT_NAME},
# Since this is the top level CMakeLists.txt, the project name is also accessible
# with ${CMAKE_PROJECT_NAME} (both CMake variables are in-sync within the top level
# build script scope).
#
# Netty expects the library to have a specific name
# See this log excerpt from 4.2.7.Final:
#   java.lang.UnsatisfiedLinkError: dlopen failed: library "libnetty_transport_native_epoll.so" not found
#   ...
#   at io.netty.util.internal.NativeLibraryLoader.loadLibrary(NativeLibraryLoader.java:387)
#
# and in this file the .so name is assumed to come from the project name (as defined by the add_library
# directive that uses CMAKE_PROJECT_NAME, further down)
project("netty_transport_native_epoll")

# Build Netty's JNI utils library, required by the Netty epoll native transport lib.
# UNSTABLE REPO, NO API PROMISE.
#
# NOTE: the usage of glob is frowned upon because it breaks the detection of changes (new src does not
#       cause cmake files to be re-evaluated) and CONFIGURE_DEPENDS has perf implications.
#       Please research the topic before settling on a use that is suited for production code.
cmake_path(SET NETTY_JNI_UTILS_SRC_DIR "${NETTY-JNI-UTIL_REPO_DIR}/src/main/c")
message("netty jni utils source dir: ${NETTY_JNI_UTILS_SRC_DIR}")
file(GLOB NETTY_JNI_UTILS_SOURCES "${NETTY_JNI_UTILS_SRC_DIR}/*.c")
file(GLOB NETTY_JNI_UTILS_HEADERS "${NETTY_JNI_UTILS_SRC_DIR}/*.h")
# Creates and names a library, sets it as either STATIC
# or SHARED, and provides the relative paths to its source code.
# You can define multiple libraries, and CMake builds them for you.
# Gradle automatically packages shared libraries with your APK.
add_library(netty-jni-utils
        STATIC
        ${NETTY_JNI_UTILS_SOURCES})

# Build Netty's native unix common library, required by the epoll native transport library
#
# NOTE: the usage of glob is frowned upon because it breaks the detection of changes (new src does not
#       cause cmake files to be re-evaluated) and CONFIGURE_DEPENDS has perf implications.
#       Please research the topic before settling on a use that is suited for production code.
cmake_path(SET TRANSPORT_NATIVE_UNIX_COMMON_SRC_DIR ${NETTY_REPO_DIR}/transport-native-unix-common/src/main/c)
message("transport native unix common source dir: ${TRANSPORT_NATIVE_UNIX_COMMON_SRC_DIR}")
file(GLOB TRANSPORT_NATIVE_UNIX_COMMON_SOURCES "${TRANSPORT_NATIVE_UNIX_COMMON_SRC_DIR}/*.c")
file(GLOB TRANSPORT_NATIVE_UNIX_COMMON_HEADERS "${TRANSPORT_NATIVE_UNIX_COMMON_SRC_DIR}/*.h")
add_library(netty-transport-native-common
        STATIC
        ${TRANSPORT_NATIVE_UNIX_COMMON_SOURCES})
target_include_directories(netty-transport-native-common
        PRIVATE
        ${NETTY_JNI_UTILS_SRC_DIR})
target_link_libraries(netty-transport-native-common netty-jni-utils)

# Finally, build Netty's epoll native transport library
cmake_path(SET EPOLL_TRANSPORT_SRC_DIR ${NETTY_REPO_DIR}/transport-native-epoll/src/main/c)
message("epoll transport source dir: ${EPOLL_TRANSPORT_SRC_DIR}")
# In this top level CMakeLists.txt, ${CMAKE_PROJECT_NAME} is used to define
# the target library name; in the sub-module's CMakeLists.txt, ${PROJECT_NAME}
# is preferred for the same purpose.
add_library(${CMAKE_PROJECT_NAME}
        SHARED
        # List C/C++ source files with relative paths to this CMakeLists.txt.
        # They're manually listed, here, instead of using GLOB like for the jni util repo so that
        # there's more control over what is being built
        ${EPOLL_TRANSPORT_SRC_DIR}/netty_epoll_linuxsocket.c
        ${EPOLL_TRANSPORT_SRC_DIR}/netty_epoll_native.c)
target_include_directories(${CMAKE_PROJECT_NAME}
        PRIVATE
        ${TRANSPORT_NATIVE_UNIX_COMMON_SRC_DIR}
        ${NETTY_JNI_UTILS_SRC_DIR})
# Specifies libraries CMake should link to your target library. You
# can link libraries from various origins, such as libraries defined in this
# build script, prebuilt third-party libraries, or Android system libraries.
target_link_libraries(${CMAKE_PROJECT_NAME}
        # List libraries link to the target library
        netty-transport-native-common
        netty-jni-utils
)

# Now build a separate, internal library
# This is just left as an example in case you need to add custom logic in a separate library.
project("nettyepollandroidtest")
add_library(${CMAKE_PROJECT_NAME}
        SHARED
        native-lib.cpp)
target_link_libraries(${CMAKE_PROJECT_NAME}
        android
        log)

