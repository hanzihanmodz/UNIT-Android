
#include <jni.h>
#include <sstream>
#include <string>
#include <vector>
#include <iostream>
#include <exception>
#include "app.hpp"

extern "C"
JNIEXPORT jstring JNICALL
Java_com_hanzihan_unit_NativeBridge_runUnit(JNIEnv* env, jobject /* thiz */, jobjectArray input) {
    std::ostringstream captured;
    auto* oldOut = std::cout.rdbuf(captured.rdbuf());
    auto* oldErr = std::cerr.rdbuf(captured.rdbuf());
    int result = 0;
    try {
        jsize count = env->GetArrayLength(input);
        std::vector<std::string> values;
        values.reserve(static_cast<size_t>(count) + 1);
        values.emplace_back("unit");
        for (jsize i = 0; i < count; ++i) {
            auto item = static_cast<jstring>(env->GetObjectArrayElement(input, i));
            const char* chars = env->GetStringUTFChars(item, nullptr);
            values.emplace_back(chars ? chars : "");
            if (chars) env->ReleaseStringUTFChars(item, chars);
            env->DeleteLocalRef(item);
        }
        std::vector<char*> argv;
        argv.reserve(values.size());
        for (auto& value : values) argv.push_back(value.data());

        auto& app = unit::App::GetInstance();
        try {
            app.Parse(static_cast<int>(argv.size()), argv.data());
            app.LogInfo("Operation finished.");
        } catch (const CLI::ParseError& e) {
            result = app.GetExitErrCode(e);
        } catch (const std::exception& e) {
            app.LogError(e.what());
            result = 1;
        }
        unit::App::ResetInstance();
    } catch (const std::exception& e) {
        captured << "[JNI ERROR] " << e.what() << "\n";
        result = 1;
        unit::App::ResetInstance();
    }
    std::cout.rdbuf(oldOut);
    std::cerr.rdbuf(oldErr);
    captured << "\n[exit code: " << result << "]";
    return env->NewStringUTF(captured.str().c_str());
}
