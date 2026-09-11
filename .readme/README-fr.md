<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Plugin d'exécution native libimagequant 2.17.0 pour AutoJs6</p>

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

### Langues (Languages)

******

Le README.md actuel prend en charge les langues suivantes:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- Français [fr] # actuel
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

******

### Introduction

******

Le plugin Image Quantization d'AutoJs6 fournit les runtimes natifs libimagequant 2.17.0 et libpng 1.6.49 utilisés pour les demandes de quantification de qualité PNG.

### Exemple exécutable et guide complet

Placez `input.png` à côté de l'exemple pour créer `output.quantized.png`. Le script affiche les tailles avant et après, la qualité obtenue, l'erreur de quantification et le pic de mémoire de travail supplémentaire. Le guide complet couvre le choix de l'ABI, toutes les options, les champs de résultat et les codes d'erreur.

- [Script AutoJs6 directement exécutable](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Guide complet de quantification PNG (anglais)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Comparaison du résultat

Cet exemple 1536x1024 a été traité par le véritable chemin JNI x86_64 du plugin avec 256 couleurs, speed 4, des limites de qualité best effort et un tramage de 1.0. x86_64 verrouille le fichier affiché octet par octet; la porte quatre ABI vérifie aussi la structure indexée, le taux de compression et l'erreur RGB décodée.

| PNG truecolor original | PNG quantifié par le plugin |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="PNG truecolor original" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG quantifié par le plugin" width="480" /> |
| 2,416,557 octets, truecolor | 724,168 octets, palette de 256 couleurs |

Le fichier perd `1,692,389` octets, soit `70.03%`. Le plugin rapporte une qualité obtenue de `69` et une erreur de `9.832701580618945`; le SSIM des pixels décodés vaut `0.860355` et le PSNR `33.5517 dB`.

À 100%, un léger grain de tramage apparaît dans le ciel lisse et la végétation floue, et quelques textures peu contrastées fusionnent. Les contours, la peau des agrumes, l'émail, le lin et le bois restent nets. Il s'agit d'un exemple réel, pas d'un taux garanti pour toute image.

******

### Contrat du plugin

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

ImageQuantPluginInfoService publie PluginInfo via IPluginInfoProvider. L'hôte conserve le pont Java et ne charge la charge native dans son processus qu'après les contrôles de compatibilité et de confiance.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Les APK à ABI unique signalent une seule ABI. L'APK universal signale les quatre ABI et est recommandé lorsque APK Builder doit produire plusieurs architectures.

******

### Compilation et vérification

******

Compile les deux variantes, exécute les tests JVM et applique les contrôles APK, ELF, JNI, métadonnées et licences:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

La vérification d'une version publiable exige également le fichier `sign.properties`, ignoré par Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### Comportement à l'exécution

******

Le plugin ne possède pas d'interface autonome. Un hôte normal le découvre à la demande et vérifie l'installation, l'activation et la version pour chaque requête. Redémarrez AutoJs6 après le remplacement d'une charge native déjà chargée.

******

### Historique des versions

******

# v1.0.1

###### 2026/09/11

* `Amélioration` Vérification à la compilation de l'alignement des pages de 16 KB des bibliothèques natives 64 bits, avec contrôle du contrat manifest et rapports JSON

# v1.0.0

###### 2026/08/31

* `Fonctionnalité` Ajoute `OPTIONS_API_VERSION=4` avec securite des ressources: les limites configurables par defaut de 16000000 pixels et 256 MiB de memoire de travail supplementaire echouent avec des details types avant un OOM; les resultats indiquent le pic de memoire comptabilise et l'annulation explicite ou l'arret du script interrompent le travail natif actif
* `Fonctionnalité` Ajoute des entrees et sorties aux couleurs correctes avec `OPTIONS_API_VERSION=3`: les Bitmaps courants, materiels et a large gamut sont normalises en sRGB; `preserveAlpha` controle tRNS ou la sortie opaque; et la nouvelle entree FileDescriptor diffuse le PNG sans construire un tableau complet d'octets encodes
* `Fonctionnalité` Publication du plugin autonome libimagequant 2.17.0 et libpng 1.6.49 pour AutoJs6 avec découverte par le contrat version 1
* `Fonctionnalité` Ajout d'APK à ABI unique pour arm64-v8a, armeabi-v7a, x86 et x86_64, ainsi que d'un APK universal contenant quatre bibliothèques libpngquant_bridge.so autonomes compilées avec c++_static, une pour chaque ABI
* `Fonctionnalité` Ajout des métadonnées localisées et des documents complets GPLv3, licences d'origine, offre de source correspondante et compilation reproductible
* `Correctif` Renforcement du pont JNI avec des lignes respectant stride, la vérification des retours et tailles, une limite C pour longjmp de libpng et la conversion en exceptions Java
* `Amélioration` Ajoute la regression JNI sur quatre ABI, des references stables de palette et de pixels, le fuzzing deterministe des dispositions invalides et la verification des empreintes ELF d'execution apres reconstruction propre face a `BUILD-SOURCE.md`
* `Amélioration` Ajoute un exemple AutoJs6 PNG vers PNG executable, des guides bilingues sur les parametres, l'installation et le depannage, ainsi qu'une comparaison reelle protegee par empreinte avec une reduction de 70.03% verifiee sur quatre ABI
* `Amélioration` Ajout de contrôles JVM et APK pour les métadonnées, ABI, architecture ELF, origine NDK, exports JNI, dépendances statiques et licences
* `Amélioration` Les noms des APK publiés incluent maintenant la version, la variante ABI et le résumé CRC32

##### Pour plus d'historique des versions

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-fr.md)

******

### Licence

******

Le pont et la distribution libimagequant sont fournis sous GPLv3 ou ultérieure. libpng conserve sa licence d'origine. Le runtime C++ LLVM lié statiquement relève de la licence Apache 2.0 avec exceptions LLVM.

Chaque APK contient `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` et `BUILD-SOURCE.md` sous `assets/licenses/imagequant/`. Le code source natif correspondant complet se trouve dans `app/src/main/cpp/`.

******

### Structure des ressources

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contient les descriptions localisées du plugin; `plugin_instruction.md` contient les instructions d'utilisation affichées par l'hôte. README et CHANGELOG sont générés depuis des sources JSON par `.python/generate_markdown.py`, et la sortie CHANGELOG complète est écrite dans `app/src/main/assets/doc/`.

******

### Liens

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
