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
