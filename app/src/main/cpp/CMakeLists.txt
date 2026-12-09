cmake_minimum_required(VERSION 3.22.1)
project(kemzy_config)

add_library(kemzy_config SHARED kemzy_config.cpp)

find_library(log-lib log)
target_link_libraries(kemzy_config ${log-lib})
