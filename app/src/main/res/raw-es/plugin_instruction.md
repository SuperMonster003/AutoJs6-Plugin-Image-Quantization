El plugin Image Quantization añade a AutoJs6 la cuantización PNG (compresión con pérdida): convierte los PNG de color verdadero en PNG de paleta con menos colores y archivos más pequeños, casi sin diferencia visible. Usa libimagequant, el motor de pngquant, no tiene interfaz propia y AutoJs6 lo llama automáticamente cuando hace falta.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. Llame a `images.quantizeToFile` o `images.quantize` en un script para comprimir un PNG. Más ejemplos a continuación.

### Uso en scripts

Cuantice una imagen directamente en un archivo y compruebe la calidad y el tamaño obtenidos:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

Para comprobar la calidad antes de decidir si guardar, use `images.quantize`, que devuelve los bytes codificados:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` fija el número de colores de la paleta (2 - 256), y `maxQuality` y `minQuality` el intervalo de calidad (0 - 100); un `minQuality` que no se puede alcanzar lanza una excepción.
- `speed` va de 1 a 10: los valores bajos dan más calidad pero tardan más; `ditheringLevel` va de 0 a 1 y fija la intensidad del tramado.
- AutoJs6 también usa este plugin cuando se llama a `images.save`, `images.compress` y métodos similares con el formato PNG y una calidad distinta de 100; `images.compress` usa por defecto PNG con calidad 60.
- MCP Server, Agent y `plugins.tools` pueden llamar a la herramienta `imagequant_quantize` de este plugin, que acepta las mismas opciones que `images.quantize`.

### Requisitos

- Android 7.0 o posterior, AutoJs6 6.8.0 o posterior.
- El plugin no tiene interfaz ni icono en el lanzador y no requiere permisos adicionales; AutoJs6 abre los archivos de imagen que se leen y escriben.

### Preguntas frecuentes

**Motivos por los que se sigue usando la versión anterior tras actualizar el plugin**

Una vez cargado, el motor de cuantización permanece en el proceso de AutoJs6, así que actualizar el plugin no sustituye la versión en uso. Salga por completo de AutoJs6 y vuelva a iniciarlo para que la nueva versión surta efecto.

**Motivos por los que la cuantización lanza una excepción**

Causas habituales: este plugin está desactivado en el Centro de plugins o no es compatible con AutoJs6; la imagen supera los 16 millones de píxeles o necesita más de 256 MiB de memoria; se fija un `minQuality` que el número de colores no alcanza. En los dos últimos casos, ajuste `maxPixels`, `maxMemoryBytes`, `maxColors` o `minQuality`.

Consulte la sección "Guardar y comprimir" de [Documentación de AutoJs6 > Imágenes](https://supermonster003.github.io/AutoJs6-Documentation/#/image) para todas las opciones y valores devueltos, y la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization) para más información.
