<div align="center">

# Image Quantization

Plugin de runtime nativo libimagequant 2.17.0 para AutoJs6

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## Idiomas

Este README está disponible en los siguientes idiomas:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- Español [es] # actual
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

## Introducción

El plugin Image Quantization de AutoJs6 proporciona los runtimes nativos libimagequant 2.17.0 y libpng 1.6.49 para las solicitudes de cuantización de calidad PNG.

## Contrato del plugin

- Application ID: `io.github.supermonster003.autojs6.plugin.imagequant`
- Plugin ID and engine: `imagequant`
- Variant: `2.17.0`
- Contract version: `1`
- Required host version code: `5239`
- Native library: `libpngquant_bridge.so`
- Android NDK: `26.1.10909125`
- STL: `c++_static`
- Runtime probe: `libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static`
- Discovery: `org.autojs.plugin.INFO` and `org.autojs.plugin.IMAGE_QUANT`
- Category: `imagequant-runtime`

ImageQuantPluginInfoService publica PluginInfo mediante IPluginInfoProvider. El host conserva el puente Java y carga el binario del plugin en su proceso solo después de superar las comprobaciones de compatibilidad y confianza.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

Los APK de una ABI informan de una sola ABI. El APK universal informa de las cuatro y se recomienda cuando APK Builder debe producir varias arquitecturas.

## Compilación y verificación

Compila ambas variantes, ejecuta las pruebas JVM y aplica las verificaciones de APK, ELF, JNI, metadatos y licencias:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## Comportamiento en ejecución

El plugin no tiene interfaz independiente. Un host normal lo descubre cuando es necesario y vuelve a comprobar instalación, habilitación y versión en cada solicitud. Reinicia AutoJs6 tras sustituir un binario nativo ya cargado.

## Historial de versiones

# v1.0.0

###### 2026/07/23

* `Función` Publicó el plugin independiente de runtime nativo libimagequant 2.17.0 y libpng 1.6.49 para AutoJs6 con descubrimiento por contrato versión 1
* `Función` Añadió APK para arm64-v8a, armeabi-v7a, x86, x86_64 y universal con un único libpngquant_bridge.so autocontenido compilado con c++_static
* `Función` Incluyó metadatos localizados y los materiales completos de GPLv3, licencias originales, oferta de código fuente y compilación reproducible
* `Corrección` Reforzó el puente JNI con filas que respetan stride, comprobación de retornos y tamaños, límite C para longjmp de libpng y conversión a excepciones Java
* `Mejora` Añadió verificaciones JVM y APK para metadatos, ABI, arquitectura ELF, origen NDK, exportaciones JNI, dependencias estáticas y licencias

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-es.md)

## Licencia

El puente y la distribución de libimagequant se ofrecen bajo GPLv3 o posterior. libpng conserva su licencia original. El runtime de C++ de LLVM enlazado estáticamente se rige por la licencia Apache 2.0 con excepciones de LLVM.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## Enlaces

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
