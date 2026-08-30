#!/usr/bin/env bash
set -euo pipefail

abi="${1:?usage: run-abi-instrumentation.sh <abi>}"
case "$abi" in
  arm64-v8a|armeabi-v7a|x86|x86_64) ;;
  *)
    echo "Unsupported Image Quantization ABI: $abi" >&2
    exit 2
    ;;
esac

target_apk="$(find app/build/outputs/apk/debug -maxdepth 1 -type f -name "*-${abi}.apk" -print -quit)"
test_apk="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
if [[ -z "$target_apk" || ! -f "$test_apk" ]]; then
  echo "ABI target or instrumentation APK is missing for $abi" >&2
  exit 2
fi

# --abi is required for the native-free instrumentation APK as well. Without
# it, Android starts the runner with the device's preferred bitness and a
# 32-bit target library cannot be loaded on a 64/32-bit runtime.
adb install -r -t --abi "$abi" "$target_apk"
adb install -r -t --abi "$abi" "$test_apk"

instrumentation_output="$(adb shell am instrument -w -r \
  -e class io.github.supermonster003.autojs6.plugin.imagequant.PngQuantRegressionInstrumentedTest,io.github.supermonster003.autojs6.plugin.imagequant.PngQuantDocumentationInstrumentedTest \
  -e pngquantExpectedAbi "$abi" \
  io.github.supermonster003.autojs6.plugin.imagequant.test/androidx.test.runner.AndroidJUnitRunner)"
printf '%s\n' "$instrumentation_output"
printf '%s\n' "$instrumentation_output" | grep -Fq 'OK (4 tests)' || {
  echo "Image Quantization $abi regression suite did not pass" >&2
  exit 1
}
printf '%s\n' "$instrumentation_output" | grep -Fq 'INSTRUMENTATION_CODE: -1' || {
  echo "Image Quantization $abi runner did not finish successfully" >&2
  exit 1
}
