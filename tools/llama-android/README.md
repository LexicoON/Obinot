# llama.cpp Android optimizado para Obinot

`shared/libs/llama-android-obinot-opt.aar` reemplaza a `dev.ffmpegkit-maintained:llama-android:0.1.1`
(misma API Kotlin `dev.ffmpegkit.llama.*`, sin cambios en la app).

## Qué cambia respecto al AAR original

1. **Compilado para ARMv8.2-A con dotprod + fp16** (`-DGGML_CPU_ARM_ARCH=armv8.2-a+dotprod+fp16`,
   `GGML_NATIVE=OFF`), que es lo que soporta el Exynos 1280 del SM-A256E (Cortex-A78/A55) y
   cualquier ARMv8.2-A moderno. El AAR de Maven se compilaba con el baseline armv8-a (sin dotprod).
2. **Sampler con penalties + min_p** en `llama_jni.cpp`:
   - `llama_sampler_init_penalties(64, 1.05f, 0, 0)` (recomendación de Liquid para LFM2.5 1.2B)
   - `llama_sampler_init_min_p(0.05f, 1)`
   El AAR de Maven solo aplicaba top_k/top_p/temp/dist.
3. **Reutilización de prefijo KV** entre llamadas `complete()` consecutivas en modelos de
   atención pura (se para siempre que el nuevo prompt comparte comienzo con el anterior).
   Se desactiva explícitamente para modelos híbridos/recurrentes (LFM2.5 usa estado
   short-conv, que no se puede rebobinar), así que con LFM2.5 no cambia nada.

Base: `ffmpegkit-maintained/llama-android` v0.1.1, submodule `llama.cpp` `2da6686` (b9878).
El parche exacto está en `llama_jni.patch`.

## Cómo reconstruirlo

```bash
# Requiere Android NDK (probado con 29.0.14206865) y cmake
git clone --depth 1 --recurse-submodules --shallow-submodules \
  https://github.com/ffmpegkit-maintained/llama-android
cd llama-android
git apply /ruta/a/llama_jni.patch

NDK=$ANDROID_HOME/ndk/29.0.14206865
cmake -S library/src/main/jni -B build \
  -DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-24 -DANDROID_STL=c++_shared \
  -DCMAKE_BUILD_TYPE=Release \
  -DGGML_CPU_ARM_ARCH=armv8.2-a+dotprod+fp16 \
  -DGGML_OPENMP=OFF -DGGML_VULKAN=OFF -DGGML_LLAMAFILE=OFF -DLLAMA_CURL=OFF \
  -DLLAMA_BUILD_TESTS=OFF -DLLAMA_BUILD_EXAMPLES=OFF -DLLAMA_BUILD_SERVER=OFF \
  -DLLAMA_BUILD_TOOLS=OFF -DLLAMA_BUILD_COMMON=OFF
cmake --build build --target llama_jni -j2

# Empaquetar: reusar classes.jar/AndroidManifest del AAR de Maven 0.1.1
# y sustituir jni/arm64-v8a/{libllama_jni,libllama,libggml,libggml-base,libggml-cpu,libc++_shared}.so
# por los de build/bin/ (libc++_shared.so de la misma NDK).
```

## Verificación

- `strings libllama_jni.so | grep -i dotprod` no prueba nada por sí solo; el build de CMake
  imprime `Adding CPU backend variant ggml-cpu: -march=armv8.2-a+dotprod+fp16`.
- En dispositivo, `Llama.getSystemInfo()` debe reportar `NEON = 1` y la CPU/features de ggml.
- ABI: armor64-v8a, minSdk 24, páginas 16 KB (`-Wl,-z,max-page-size=16384`).
