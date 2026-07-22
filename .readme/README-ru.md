<div align="center">

# Image Quantization

Плагин нативной среды libimagequant 2.17.0 для AutoJs6

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## Языки

Этот README доступен на следующих языках:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- Русский [ru] # текущий
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

## Введение

Плагин Image Quantization для AutoJs6 предоставляет нативную среду libimagequant 2.17.0 и libpng 1.6.49 для запросов квантования качества PNG.

## Контракт плагина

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

ImageQuantPluginInfoService публикует PluginInfo через IPluginInfoProvider. Хост сохраняет мост Java и загружает нативный модуль в свой процесс только после проверок совместимости и доверия.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

APK для одной ABI сообщает одну ABI. universal APK сообщает все четыре ABI и рекомендуется, когда APK Builder должен создавать несколько архитектур.

## Сборка и проверка

Собирает оба варианта, запускает тесты JVM и применяет проверки APK, ELF, JNI, метаданных и лицензий:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## Поведение среды

У плагина нет отдельного интерфейса. Обычный хост обнаруживает его по запросу и проверяет установку, включение и версию для каждого запроса. Перезапустите AutoJs6 после замены уже загруженного нативного модуля.

## История версий

# v1.0.0

###### 2026/07/23

* `Функция` Выпущен автономный плагин нативной среды libimagequant 2.17.0 и libpng 1.6.49 для AutoJs6 с обнаружением по контракту версии 1
* `Функция` Добавлены APK arm64-v8a, armeabi-v7a, x86, x86_64 и universal с одной автономной libpngquant_bridge.so, собранной с c++_static
* `Функция` Добавлены локализованные метаданные и полные материалы GPLv3, исходных лицензий, предложения исходного кода и воспроизводимой сборки
* `Исправление` Укреплен мост JNI с учетом stride, проверкой возвратов и размеров, чистой границей C для longjmp libpng и преобразованием исключений Java
* `Улучшение` Добавлены проверки JVM и APK для метаданных, ABI, архитектуры ELF, происхождения NDK, экспортов JNI, статических зависимостей и лицензий

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ru.md)

## Лицензия

Мост и дистрибутив libimagequant предоставляются по GPLv3 или более поздней версии. libpng сохраняет исходную лицензию. Статически скомпонованная среда выполнения LLVM C++ лицензируется по Apache License 2.0 с исключениями LLVM.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## Ссылки

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
