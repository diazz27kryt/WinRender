cmake_minimum_required(VERSION 3.22.1)
project(winrender_plugin LANGUAGES C CXX)

set(MOBILEGLUES_SOURCE_DIR
    "${CMAKE_CURRENT_LIST_DIR}/../../../../third_party/MobileGlues/MobileGlues-cpp")

if(NOT EXISTS "${MOBILEGLUES_SOURCE_DIR}/CMakeLists.txt")
    message(FATAL_ERROR
        "MobileGlues source is missing. Run the prepare-mobileglues workflow step.")
endif()

add_subdirectory(
    "${MOBILEGLUES_SOURCE_DIR}"
    "${CMAKE_CURRENT_BINARY_DIR}/mobileglues"
)
