#include <jni.h>
#include <array>
#include <mutex>

namespace {
constexpr jsize kValueCount = 18;
std::array<jint, kValueCount> g_values{};
std::mutex g_mutex;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_kemzy_dlsconfig_NativeConfigBridge_nativeApplyConfig(
        JNIEnv* env, jobject /* thiz */, jintArray values) {
    if (values == nullptr || env->GetArrayLength(values) != kValueCount) {
        return JNI_FALSE;
    }

    std::array<jint, kValueCount> next{};
    env->GetIntArrayRegion(values, 0, kValueCount, next.data());
    if (env->ExceptionCheck()) {
        return JNI_FALSE;
    }

    for (jint value : next) {
        if (value < 10 || value > 100) return JNI_FALSE;
    }

    {
        std::lock_guard<std::mutex> lock(g_mutex);
        g_values = next;
    }
    return JNI_TRUE;
}

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_kemzy_dlsconfig_NativeConfigReader_nativeReadConfig(
        JNIEnv* env, jobject /* thiz */) {
    std::array<jint, kValueCount> snapshot{};
    {
        std::lock_guard<std::mutex> lock(g_mutex);
        snapshot = g_values;
    }

    // Native defaults are 50 until the UI submits its first valid preset.
    for (jint& value : snapshot) {
        if (value == 0) value = 50;
    }

    jintArray result = env->NewIntArray(kValueCount);
    if (result == nullptr) return nullptr;
    env->SetIntArrayRegion(result, 0, kValueCount, snapshot.data());
    return result;
}
