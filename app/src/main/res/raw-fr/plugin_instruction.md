Le plugin Image Quantization ajoute à AutoJs6 la quantification PNG (compression avec perte): il convertit les PNG en couleurs vraies en PNG à palette, avec moins de couleurs et des fichiers plus petits, presque sans différence visible. Il utilise libimagequant, le moteur de pngquant, n'a pas d'interface propre et AutoJs6 l'appelle automatiquement au besoin.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Appelez `images.quantizeToFile` ou `images.quantize` dans un script pour compresser un PNG. Des exemples suivent.

### Utilisation dans les scripts

Quantifiez une image directement dans un fichier et vérifiez la qualité et la taille obtenues:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

Pour vérifier la qualité avant de décider d'enregistrer, utilisez `images.quantize`, qui renvoie les octets encodés:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` fixe le nombre de couleurs de la palette (2 - 256), `maxQuality` et `minQuality` la plage de qualité (0 - 100); un `minQuality` impossible à atteindre lève une exception.
- `speed` va de 1 à 10, une valeur plus basse donnant une meilleure qualité mais un traitement plus long; `ditheringLevel` va de 0 à 1 et fixe l'intensité du tramage.
- AutoJs6 utilise aussi ce plugin lorsque `images.save`, `images.compress` et les méthodes similaires sont appelées au format PNG avec une qualité différente de 100; `images.compress` utilise par défaut le PNG avec une qualité de 60.
- MCP Server, Agent et `plugins.tools` peuvent appeler l'outil `imagequant_quantize` de ce plugin, qui accepte les mêmes options que `images.quantize`.

### Prérequis

- Android 7.0 ou version ultérieure, AutoJs6 6.8.0 ou version ultérieure.
- Le plugin n'a ni interface ni icône de lancement et ne nécessite aucune autorisation supplémentaire; AutoJs6 ouvre les fichiers image lus et écrits.

### Questions fréquentes

**Raisons pour lesquelles l'ancienne version reste utilisée après une mise à jour du plugin**

Une fois chargé, le moteur de quantification reste dans le processus d'AutoJs6; la mise à jour du plugin ne remplace donc pas la version en cours d'utilisation. Quittez complètement AutoJs6 puis relancez-le pour que la nouvelle version prenne effet.

**Raisons pour lesquelles la quantification lève une exception**

Causes fréquentes: ce plugin est désactivé dans le Centre des plugins ou incompatible avec AutoJs6; l'image dépasse 16 millions de pixels ou nécessite plus de 256 Mio de mémoire; un `minQuality` est fixé que le nombre de couleurs ne permet pas d'atteindre. Dans les deux derniers cas, ajustez `maxPixels`, `maxMemoryBytes`, `maxColors` ou `minQuality`.

Toutes les options et valeurs de retour sont décrites dans la section "Enregistrement et compression" de [Documentation AutoJs6 > Images](https://supermonster003.github.io/AutoJs6-Documentation/#/image); les autres informations se trouvent sur la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization).
