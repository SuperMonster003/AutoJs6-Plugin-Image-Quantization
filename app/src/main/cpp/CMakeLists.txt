cmake_minimum_required(VERSION 3.22)
project(pngquant_bridge LANGUAGES C CXX)

set(CMAKE_C_STANDARD 99)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_library(ANDROID_JNIGRAPHICS_LIBRARY jnigraphics REQUIRED)
find_library(ANDROID_LOG_LIBRARY log REQUIRED)
find_library(ANDROID_ZLIB_LIBRARY z REQUIRED)

# libpng is an implementation detail of the bridge. Never publish its shared
# targets beside libpngquant_bridge.so.
set(PNG_SHARED OFF CACHE BOOL "Build shared libpng" FORCE)
set(PNG_STATIC ON CACHE BOOL "Build static libpng" FORCE)
set(PNG_TESTS OFF CACHE BOOL "Build libpng tests" FORCE)
set(PNG_TOOLS OFF CACHE BOOL "Build libpng tools" FORCE)
# libpng 1.6.49 keeps this legacy option enabled by default and warns only when
# it is disabled. PNG_TOOLS above is the authoritative switch.
set(PNG_EXECUTABLES ON CACHE BOOL "Deprecated libpng compatibility option" FORCE)
set(PNG_FRAMEWORK OFF CACHE BOOL "Build libpng framework" FORCE)
add_subdirectory(external/libpng EXCLUDE_FROM_ALL)

set(LIBIMAGEQUANT_SOURCES
    external/libimagequant/blur.c
    external/libimagequant/kmeans.c
    external/libimagequant/libimagequant.c
    external/libimagequant/mediancut.c
    external/libimagequant/mempool.c
    external/libimagequant/nearest.c
    external/libimagequant/pam.c
)
add_library(imagequant STATIC ${LIBIMAGEQUANT_SOURCES})
set_target_properties(imagequant PROPERTIES POSITION_INDEPENDENT_CODE ON)
target_include_directories(imagequant PUBLIC external/libimagequant)

add_library(
    pngquant_bridge
    SHARED
    PngMemoryEncoder.c
    PngQuantBridge.cpp
)
target_include_directories(
    pngquant_bridge
    PRIVATE
    external/libimagequant
    external/libpng
)
target_compile_options(
    pngquant_bridge
    PRIVATE
    -Wall
    -Wextra
    -Werror=return-type
)
target_link_libraries(
    pngquant_bridge
    PRIVATE
    ${ANDROID_JNIGRAPHICS_LIBRARY}
    imagequant
    png_static
    ${ANDROID_ZLIB_LIBRARY}
    ${ANDROID_LOG_LIBRARY}
)

# Explicit for every ABI, including when a toolchain default changes.
target_link_options(pngquant_bridge PRIVATE -Wl,-z,max-page-size=16384 -Wl,-z,common-page-size=16384)
