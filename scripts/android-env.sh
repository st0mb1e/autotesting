# Source this file from the project root before working with the Android SDK.
# The local SDK has its own AVD directory, separate from Android Studio's devices.
if [ -z "${ANDROID_HOME:-}" ] && [ -d "$PWD/.local/android-sdk" ]; then
    export ANDROID_HOME="$PWD/.local/android-sdk"
fi
if [ "${ANDROID_HOME:-}" = "$PWD/.local/android-sdk" ]; then
    export ANDROID_USER_HOME="$PWD/.local/android-user"
    export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
fi
: "${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK directory}"
: "${JAVA_HOME:?Set JAVA_HOME to your JDK directory}"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$JAVA_HOME/bin:$PATH"
