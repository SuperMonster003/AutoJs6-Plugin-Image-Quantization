******

### Historial de versiones

******

# v1.1.1

###### 2026/12/04

* `Mejora` Se reescribieron las instrucciones del Centro de plugins en cuatro partes: primeros pasos, uso en scripts, requisitos y preguntas frecuentes
* `Mejora` Se reemplazaron los enlaces a autojs6.com por sus direcciones en GitHub (el dominio caduca en marzo de 2027)

# v1.1.0

###### 2026/10/16

* `Función` Herramienta de plugin imagequant_quantize, para que MCP, Agent y la API de scripts plugins.tools cuanticen una imagen o la pantalla en un PNG de paleta: las opciones son las de images.quantize (quality / minQuality / maxQuality, maxColors, speed, ditheringLevel, posterizeBits, preserveAlpha), AutoJs6 escribe el PNG en el directorio de trabajo y el resultado indica su tamaño, la calidad alcanzada y el error de cuantización; la cuantización se ejecuta en el propio proceso del plugin y rechaza imágenes de más de 16 megapíxeles o que necesiten más de 256 MiB de memoria de trabajo (requiere AutoJs6 6.8.0 o posterior)
* `Dependencia` Se añade el AAR del contrato de herramientas de plugins de AutoJs6 (versión de contrato 1, compilado desde una revisión fija del código fuente de AutoJs6, con longitud y SHA-256 verificados)

# v1.0.4

###### 2026/10/05

* `Mejora` Los iconos del centro de plugins usan los tamaños, posiciones, imágenes claras y oscuras y fondos circulares ajustados en Icon Studio, conservando fuentes y parámetros reproducibles
* `Mejora` Los iconos de información de la aplicación de Android comparten las imágenes y los fondos claros y oscuros de Icon Studio, conservando las imágenes transparentes del centro de plugins y las opciones del lanzador

# v1.0.3

###### 2026/09/19

* `Corrección` Advertencias de lectura de SDK XML v4 con AGP 9.1 y comprobaciones de alineación nativa de APK activadas por error al ensamblar pruebas unitarias JVM, mediante los plugins de compilación compartidos 1.8.3
* `Mejora` compileSdk y targetSdk suben a 37 (Android 17); el comportamiento del plugin no depende del nuevo objetivo

# v1.0.2

###### 2026/09/13

* `Corrección` Las fechas de versión mantienen un formato uniforme en inglés
* `Mejora` Validación de las versiones, firmas y variantes completas de los APK antes de crear los archivos de descarga

# v1.0.1

###### 2026/09/13

* `Mejora` Organizar las funciones destacadas, los pasos de instalación y las preguntas frecuentes, y unificar las instrucciones de uso traducidas dentro de la aplicación
* `Mejora` Verificación de compilación de la alineación de páginas de 16 KB en bibliotecas nativas de 64 bits, con controles del contrato manifest e informes JSON

# v1.0.0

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
