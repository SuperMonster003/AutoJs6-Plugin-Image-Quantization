<div align="center">

# Image Quantization

Plugin d'exécution native libimagequant 2.17.0 pour AutoJs6

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## Langues

Ce README est disponible dans les langues suivantes:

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

## Introduction

Le plugin Image Quantization d'AutoJs6 fournit les runtimes natifs libimagequant 2.17.0 et libpng 1.6.49 utilisés pour les demandes de quantification de qualité PNG.

## Contrat du plugin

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

ImageQuantPluginInfoService publie PluginInfo via IPluginInfoProvider. L'hôte conserve le pont Java et ne charge la charge native dans son processus qu'après les contrôles de compatibilité et de confiance.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

Les APK à ABI unique signalent une seule ABI. L'APK universal signale les quatre ABI et est recommandé lorsque APK Builder doit produire plusieurs architectures.

## Compilation et vérification

Compile les deux variantes, exécute les tests JVM et applique les contrôles APK, ELF, JNI, métadonnées et licences:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## Comportement à l'exécution

Le plugin ne possède pas d'interface autonome. Un hôte normal le découvre à la demande et vérifie l'installation, l'activation et la version pour chaque requête. Redémarrez AutoJs6 après le remplacement d'une charge native déjà chargée.

## Historique des versions

# v1.0.0

###### 2026/07/23

* `Fonctionnalité` Publication du plugin autonome libimagequant 2.17.0 et libpng 1.6.49 pour AutoJs6 avec découverte par le contrat version 1
* `Fonctionnalité` Ajout des APK arm64-v8a, armeabi-v7a, x86, x86_64 et universal contenant un seul libpngquant_bridge.so autonome compilé avec c++_static
* `Fonctionnalité` Ajout des métadonnées localisées et des documents complets GPLv3, licences d'origine, offre de source correspondante et compilation reproductible
* `Correction` Renforcement du pont JNI avec des lignes respectant stride, la vérification des retours et tailles, une limite C pour longjmp de libpng et la conversion en exceptions Java
* `Amélioration` Ajout de contrôles JVM et APK pour les métadonnées, ABI, architecture ELF, origine NDK, exports JNI, dépendances statiques et licences

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-fr.md)

## Licence

Le pont et la distribution libimagequant sont fournis sous GPLv3 ou ultérieure. libpng conserve sa licence d'origine. Le runtime C++ LLVM lié statiquement relève de la licence Apache 2.0 avec exceptions LLVM.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## Liens

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
