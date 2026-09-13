<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>Runtime nativo de cuantización PNG para AutoJs6 que reduce los archivos PNG con libimagequant 2.17.0, el motor de pngquant</p>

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

### Idiomas (Languages)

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

### Qué es esto

Image Quantization es un plugin de runtime nativo para AutoJs6. Integra libimagequant 2.17.0 (el motor de cuantización que hay detrás de pngquant) y libpng 1.6.49 en AutoJs6 para que los scripts puedan cuantizar imágenes PNG: reducir en gran medida el número de colores y el tamaño del archivo manteniendo un resultado visualmente casi sin pérdidas. El plugin no tiene interfaz propia. Una vez instalado y habilitado en el centro de plugins, AutoJs6 lo llama automáticamente cuando hace falta.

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

### Puntos destacados

- Cuantización PNG: usa el mismo motor libimagequant 2.17.0 que pngquant para convertir PNG de color verdadero en PNG de paleta más pequeños, reduciendo a menudo el tamaño de forma notable.
- Rendimiento nativo: el núcleo se ejecuta como código nativo C/C++ a través del NDK, por lo que es rápido y controla el uso de memoria.
- Todas las arquitecturas: builds de una sola ABI para arm64-v8a, armeabi-v7a, x86 y x86_64, además de un build universal que contiene las cuatro.
- Sin interfaz ni mantenimiento: el plugin no añade icono de inicio; basta con instalarlo y habilitarlo, y AutoJs6 lo descubre e invoca a demanda.
- Abierto y conforme: incluye GPLv3, las licencias originales, la oferta de código fuente correspondiente y materiales de compilación reproducibles.
- Reforzado: el puente JNI valida estrictamente los tamaños de entrada, el stride, los valores de retorno y los errores nativos, de modo que una entrada mal formada no puede tumbar el proceso del host.

### Cómo funciona

AutoJs6 (el host) encuentra este plugin mediante su mecanismo de descubrimiento y lee el PluginInfo que declara (versión del contrato, motor, arquitecturas admitidas, etc.). Antes de cada solicitud de cuantización, el host vuelve a comprobar que el plugin esté instalado, habilitado y sea compatible, y solo entonces carga la biblioteca nativa en el proceso del host para realizar la compresión. El host siempre conserva el puente Java, y solo se carga un binario que supera las comprobaciones de compatibilidad y confianza. Nota: si la biblioteca nativa ya estaba cargada en memoria y luego se actualiza, reinicia AutoJs6 para que el cambio surta efecto.

### Instalación y uso

1. Descarga un APK desde la página Releases. Si no conoces la arquitectura de tu dispositivo, elige el build universal; para una descarga más pequeña, elige el build de una sola ABI de tu dispositivo (arm64-v8a sirve para la gran mayoría de los teléfonos modernos).
2. Instala el APK en tu dispositivo. El sistema puede pedirte permitir la instalación de aplicaciones de origen desconocido.
3. Abre AutoJs6, entra en el centro de plugins, busca Image Quantization y habilítalo.
4. Llama a la cuantización PNG desde tu script como describe la documentación de AutoJs6. El plugin no tiene interfaz independiente; el host lo orquesta todo.
5. Si actualizas el plugin con AutoJs6 ya en ejecución, reinicia AutoJs6 para que la nueva biblioteca nativa surta efecto.

### Preguntas frecuentes

**Qué hace realmente este plugin?**

Aporta a AutoJs6 la cuantización PNG (compresión con pérdidas): convierte PNG de color verdadero en PNG de paleta y los reduce de forma notable manteniendo un resultado visualmente casi sin pérdidas, como la herramienta de línea de comandos pngquant.

**Por qué no hay interfaz tras instalarlo?**

Es intencionado. Este plugin es un componente de runtime puro, sin interfaz independiente; una vez instalado y habilitado en el centro de plugins, AutoJs6 lo llama automáticamente cuando un script lo necesita.

**Qué APK debo descargar?**

Ante la duda, elige universal (contiene las cuatro arquitecturas). Para una descarga más pequeña, elige el build de una sola ABI de tu dispositivo; la mayoría de los teléfonos modernos son arm64-v8a.

**La actualización no surtió efecto. Qué hago?**

Si AutoJs6 ya había cargado la biblioteca nativa en memoria antes de la actualización, reinicia AutoJs6 e inténtalo de nuevo.

**Qué versión de AutoJs6 necesito?**

Necesitas un AutoJs6 cuyo código de versión del host sea al menos 5239. El host no cargará este plugin en versiones más antiguas.

**Qué permisos solicita y es seguro?**

El plugin no tiene interfaz independiente y solo aporta la capacidad de cuantización nativa; el host lo carga solo después de superar las comprobaciones de compatibilidad y confianza. Instálalo únicamente desde una fuente de confianza (las Releases oficiales).

### Detalles técnicos

Los detalles siguientes son para usuarios avanzados e integradores; el uso normal no los necesita. El plugin publica PluginInfo mediante ImageQuantPluginInfoService a través de IPluginInfoProvider, y el host lo descubre y carga según este contrato:

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
optionsApiVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

El host conserva el puente Java y carga el binario nativo en su proceso solo después de superar las comprobaciones de compatibilidad y confianza.

**ABI admitidas (arquitecturas de dispositivo)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Los APK de una sola ABI informan de una; el APK universal informa de las cuatro. Cuando APK Builder debe producir varias arquitecturas, instala el build universal.

**Comportamiento en ejecución**

El plugin no tiene interfaz independiente. Un host normal lo descubre cuando es necesario y vuelve a comprobar instalación, habilitación y versión en cada solicitud. Reinicia AutoJs6 tras sustituir un binario nativo ya cargado.

### Compilación y verificación

Compila ambas variantes, ejecuta las pruebas JVM y aplica las verificaciones de APK, ELF, JNI, metadatos y licencias:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

La verificación de una versión publicable también requiere el archivo `sign.properties`, ignorado por Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Roadmap

La v1.0.1 ya entrega un runtime nativo de cuantización PNG estable. El enlace de abajo enumera direcciones opcionales futuras (API de scripting, parámetros ajustables, rendimiento, pruebas y más); el estado de las casillas refleja el avance real, y los elementos sin marcar no implican que estén en la versión actual. Consulta la lista completa:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### Historial de versiones

#### v1.0.2

###### 2026/09/13

* `Corrección` Las fechas de versión mantienen un formato uniforme en inglés
* `Mejora` Validación de las versiones, firmas y variantes completas de los APK antes de crear los archivos de descarga

#### v1.0.1

###### 2026/09/13

* `Mejora` Organizar las funciones destacadas, los pasos de instalación y las preguntas frecuentes, y unificar las instrucciones de uso traducidas dentro de la aplicación
* `Mejora` Verificación de compilación de la alineación de páginas de 16 KB en bibliotecas nativas de 64 bits, con controles del contrato manifest e informes JSON

#### v1.0.0

###### 2026/08/31

* `Función` Anade `OPTIONS_API_VERSION=4` con seguridad de recursos: los limites configurables predeterminados de 16000000 pixeles y 256 MiB de memoria de trabajo adicional fallan con detalles tipados antes de OOM; los resultados informan la memoria maxima contabilizada y la cancelacion explicita o la detencion del script interrumpen el trabajo nativo activo
* `Función` Anade entrada y salida con color correcto mediante `OPTIONS_API_VERSION=3`: los Bitmaps comunes, de hardware y de gama amplia se normalizan a sRGB; `preserveAlpha` controla tRNS o la salida opaca; y la nueva entrada FileDescriptor transmite PNG sin construir una matriz completa de bytes codificados
* `Función` Primera versión: lleva la cuantización PNG (compresión con pérdidas) a AutoJs6, integrando el mismo motor que pngquant, libimagequant 2.17.0, junto con libpng 1.6.49, y descubierta automáticamente por el host mediante el contrato versión 1
* `Función` Incluye builds de una sola ABI para arm64-v8a, armeabi-v7a, x86 y x86_64, además de un build universal con las cuatro arquitecturas; si no conoces tu dispositivo, instala el build universal (cada build de una sola ABI lleva su libpngquant_bridge.so correspondiente, y el build universal incluye una biblioteca autocontenida compilada con c++_static por cada ABI)
* `Función` Incorpora documentación localizada en todos los idiomas admitidos, junto con GPLv3 y las licencias originales, la oferta de código fuente correspondiente y materiales de compilación reproducibles
* `Corrección` Reforzó el puente JNI: maneja correctamente las filas que respetan stride, comprueba con rigor los valores de retorno y tamaños nativos, confina el longjmp de libpng a una frontera C pura y convierte los errores de bajo nivel en excepciones Java para que una entrada mal formada no provoque un fallo
* `Mejora` Anade cobertura de regresion JNI para cuatro ABI, referencias estables de paleta y pixeles, fuzzing determinista de disposiciones no validas y verificacion de huellas ELF de ejecucion tras una compilacion limpia frente a `BUILD-SOURCE.md`
* `Mejora` Anade un ejemplo AutoJs6 ejecutable de PNG a PNG, guias bilingues de parametros, instalacion y solucion de problemas, y una comparacion real protegida por huellas con una reduccion de muestra del 70.03% verificada en cuatro ABI
* `Mejora` Añadió un conjunto completo de verificaciones JVM y APK que comprueban los metadatos del contrato, el inventario de ABI, la arquitectura ELF, el origen del NDK, las exportaciones JNI, las dependencias estáticas y las licencias al empaquetar, manteniendo cada versión conforme y confiable
* `Mejora` Los nombres de los APK publicados ahora incluyen la versión, la variante ABI y un resumen CRC32 para una verificación rápida al distribuir

##### Para ver más historial de versiones

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-es.md)

### Licencia

El puente y la distribución de libimagequant se ofrecen bajo GPLv3 o posterior. libpng conserva su licencia original. El runtime de C++ de LLVM enlazado estáticamente se rige por la licencia Apache 2.0 con excepciones de LLVM.

Cada APK contiene `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` y `BUILD-SOURCE.md` en `assets/licenses/imagequant/`. El código fuente nativo correspondiente completo se encuentra en `app/src/main/cpp/`.

### Estructura de recursos

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contiene descripciones localizadas del plugin; `plugin_instruction.md` contiene las instrucciones de uso que muestra el host. README y CHANGELOG se generan desde fuentes JSON mediante `.python/generate_markdown.py`, y la salida CHANGELOG completa se escribe en `app/src/main/assets/doc/`.

### Enlaces

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
