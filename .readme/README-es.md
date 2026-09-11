<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Plugin de runtime nativo libimagequant 2.17.0 para AutoJs6</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Image-Quantization?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/commit/2d76a219b8021e73e32e1d3b692a0fc152922aba"><img alt="Created" src="https://img.shields.io/date/1784742315?color=2e7d32&label=Created"/></a>
    <br>
    <a href="https://developer.android.com/studio/archive"><img alt="Android Studio" src="https://img.shields.io/badge/Android%20Studio-2023.3+-B64FC8"/></a>
    <a href="https://www.jetbrains.com/idea/download/other.html"><img alt="IntelliJ IDEA" src="https://img.shields.io/badge/IntelliJ%20IDEA-2023.3+-EE4677"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Idiomas (Languages)

******

El README.md actual admite los siguientes idiomas:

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

******

### Introducción

******

El plugin Image Quantization de AutoJs6 proporciona los runtimes nativos libimagequant 2.17.0 y libpng 1.6.49 para las solicitudes de cuantización de calidad PNG.

### Ejemplo ejecutable y guía completa

Coloca `input.png` junto al ejemplo para crear `output.quantized.png`. El script muestra los tamaños anterior y posterior, la calidad obtenida, el error de cuantización y el pico de memoria de trabajo adicional. La guía completa cubre la elección de ABI, todas las opciones, los campos de resultado y los códigos de error.

- [Script de AutoJs6 listo para ejecutar](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Guía completa de cuantización PNG (inglés)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Comparación del resultado

Esta muestra de 1536x1024 se procesó mediante la ruta JNI x86_64 real del plugin con 256 colores, speed 4, límites de calidad de mejor esfuerzo y tramado 1.0. x86_64 fija el archivo mostrado byte a byte; la puerta de cuatro ABI también verifica la estructura indexada, la compresión y el error RGB decodificado.

| PNG truecolor original | PNG cuantizado por el plugin |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="PNG truecolor original" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG cuantizado por el plugin" width="480" /> |
| 2,416,557 bytes, truecolor | 724,168 bytes, paleta de 256 colores |

El archivo reduce `1,692,389` bytes, un `70.03%`. El plugin informa calidad obtenida `69` y error `9.832701580618945`; el SSIM de píxeles decodificados es `0.860355` y el PSNR `33.5517 dB`.

Al 100%, se aprecia un grano de tramado leve en el cielo liso y la vegetación desenfocada, y se fusionan algunas texturas de poco contraste. Los bordes, la piel de los cítricos, el esmalte, el lino y la madera siguen claros. Es una muestra real, no una proporción garantizada para todas las imágenes.

******

### Contrato del plugin

******

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

ImageQuantPluginInfoService publica PluginInfo mediante IPluginInfoProvider. El host conserva el puente Java y carga el binario del plugin en su proceso solo después de superar las comprobaciones de compatibilidad y confianza.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Los APK de una ABI informan de una sola ABI. El APK universal informa de las cuatro y se recomienda cuando APK Builder debe producir varias arquitecturas.

******

### Compilación y verificación

******

Compila ambas variantes, ejecuta las pruebas JVM y aplica las verificaciones de APK, ELF, JNI, metadatos y licencias:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

La verificación de una versión publicable también requiere el archivo `sign.properties`, ignorado por Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### Comportamiento en ejecución

******

El plugin no tiene interfaz independiente. Un host normal lo descubre cuando es necesario y vuelve a comprobar instalación, habilitación y versión en cada solicitud. Reinicia AutoJs6 tras sustituir un binario nativo ya cargado.

******

### Historial de versiones

******

# v1.0.1

###### 2026/09/11

* `Mejora` Verificación de compilación de la alineación de páginas de 16 KB en bibliotecas nativas de 64 bits, con controles del contrato manifest e informes JSON

# v1.0.0

###### 2026/08/31

* `Función` Anade `OPTIONS_API_VERSION=4` con seguridad de recursos: los limites configurables predeterminados de 16000000 pixeles y 256 MiB de memoria de trabajo adicional fallan con detalles tipados antes de OOM; los resultados informan la memoria maxima contabilizada y la cancelacion explicita o la detencion del script interrumpen el trabajo nativo activo
* `Función` Anade entrada y salida con color correcto mediante `OPTIONS_API_VERSION=3`: los Bitmaps comunes, de hardware y de gama amplia se normalizan a sRGB; `preserveAlpha` controla tRNS o la salida opaca; y la nueva entrada FileDescriptor transmite PNG sin construir una matriz completa de bytes codificados
* `Función` Publicó el plugin independiente de runtime nativo libimagequant 2.17.0 y libpng 1.6.49 para AutoJs6 con descubrimiento por contrato versión 1
* `Función` Añadió APK de una sola ABI para arm64-v8a, armeabi-v7a, x86 y x86_64, además de un APK universal con cuatro binarios libpngquant_bridge.so autocontenidos compilados con c++_static, uno para cada ABI
* `Función` Incluyó metadatos localizados y los materiales completos de GPLv3, licencias originales, oferta de código fuente y compilación reproducible
* `Corrección` Reforzó el puente JNI con filas que respetan stride, comprobación de retornos y tamaños, límite C para longjmp de libpng y conversión a excepciones Java
* `Mejora` Anade cobertura de regresion JNI para cuatro ABI, referencias estables de paleta y pixeles, fuzzing determinista de disposiciones no validas y verificacion de huellas ELF de ejecucion tras una compilacion limpia frente a `BUILD-SOURCE.md`
* `Mejora` Anade un ejemplo AutoJs6 ejecutable de PNG a PNG, guias bilingues de parametros, instalacion y solucion de problemas, y una comparacion real protegida por huellas con una reduccion de muestra del 70.03% verificada en cuatro ABI
* `Mejora` Añadió verificaciones JVM y APK para metadatos, ABI, arquitectura ELF, origen NDK, exportaciones JNI, dependencias estáticas y licencias
* `Mejora` Los nombres de los APK publicados ahora incluyen la versión, la variante ABI y el resumen CRC32

##### Para ver más historial de versiones

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-es.md)

******

### Licencia

******

El puente y la distribución de libimagequant se ofrecen bajo GPLv3 o posterior. libpng conserva su licencia original. El runtime de C++ de LLVM enlazado estáticamente se rige por la licencia Apache 2.0 con excepciones de LLVM.

Cada APK contiene `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` y `BUILD-SOURCE.md` en `assets/licenses/imagequant/`. El código fuente nativo correspondiente completo se encuentra en `app/src/main/cpp/`.

******

### Estructura de recursos

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contiene descripciones localizadas del plugin; `plugin_instruction.md` contiene las instrucciones de uso que muestra el host. README y CHANGELOG se generan desde fuentes JSON mediante `.python/generate_markdown.py`, y la salida CHANGELOG completa se escribe en `app/src/main/assets/doc/`.

******

### Enlaces

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
