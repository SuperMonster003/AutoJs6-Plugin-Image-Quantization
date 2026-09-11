<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Плагин нативной среды libimagequant 2.17.0 для AutoJs6</p>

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

### Языки (Languages)

******

Текущий README.md поддерживает следующие языки:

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

******

### Введение

******

Плагин Image Quantization для AutoJs6 предоставляет нативную среду libimagequant 2.17.0 и libpng 1.6.49 для запросов квантования качества PNG.

### Готовый пример и полное руководство

Поместите `input.png` рядом с примером, чтобы получить `output.quantized.png`. Скрипт выводит размеры до и после, достигнутое качество, ошибку квантования и пик дополнительной рабочей памяти. Полное руководство описывает выбор ABI, все параметры, поля результата и коды ошибок.

- [Готовый к запуску скрипт AutoJs6](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Полное руководство по квантованию PNG (английский)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Сравнение результата

Этот пример 1536x1024 обработан реальным JNI-путем x86_64 плагина с 256 цветами, speed 4, границами качества best effort и дизерингом 1.0. x86_64 фиксирует показанный файл побайтно; четырех-ABI проверка также контролирует индексную структуру, степень сжатия и декодированную RGB-ошибку.

| Исходный truecolor PNG | PNG после квантования плагином |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="Исходный truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG после квантования плагином" width="480" /> |
| 2,416,557 байт, truecolor | 724,168 байт, палитра 256 цветов |

Файл уменьшен на `1,692,389` байт, или `70.03%`. Плагин сообщает качество `69` и ошибку `9.832701580618945`; SSIM декодированных пикселей равен `0.860355`, PSNR - `33.5517 dB`.

При масштабе 100% в гладком небе и размытой растительности заметно легкое зерно дизеринга, а некоторые низкоконтрастные текстуры сливаются. Контуры, кожура цитрусовых, глазурь, лен и древесная текстура остаются четкими. Это один реальный пример, а не обещанный коэффициент для любого изображения.

******

### Контракт плагина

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

ImageQuantPluginInfoService публикует PluginInfo через IPluginInfoProvider. Хост сохраняет мост Java и загружает нативный модуль в свой процесс только после проверок совместимости и доверия.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

APK для одной ABI сообщает одну ABI. universal APK сообщает все четыре ABI и рекомендуется, когда APK Builder должен создавать несколько архитектур.

******

### Сборка и проверка

******

Собирает оба варианта, запускает тесты JVM и применяет проверки APK, ELF, JNI, метаданных и лицензий:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Для проверки публикуемого Release APK также требуется исключенный из Git файл `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### Поведение среды

******

У плагина нет отдельного интерфейса. Обычный хост обнаруживает его по запросу и проверяет установку, включение и версию для каждого запроса. Перезапустите AutoJs6 после замены уже загруженного нативного модуля.

******

### История выпусков

******

# v1.0.1

###### 2026/09/11

* `Улучшение` Проверка выравнивания страниц 16 KB для 64-битных нативных библиотек при сборке, включая контракт manifest и отчеты JSON

# v1.0.0

###### 2026/08/31

* `Функция` Добавляет безопасный по ресурсам `OPTIONS_API_VERSION=4`: настраиваемые ограничения по умолчанию в 16000000 пикселей и 256 MiB дополнительной рабочей памяти завершаются типизированной ошибкой с деталями до OOM; результаты сообщают учтенный пик памяти, а явная отмена или остановка скрипта прерывают активную нативную работу
* `Функция` Добавлен ввод и вывод с корректной цветопередачей через `OPTIONS_API_VERSION=3`: обычные, аппаратные и широкоформатные Bitmap нормализуются в sRGB; `preserveAlpha` управляет tRNS или непрозрачным выводом; новый вход FileDescriptor потоково записывает PNG без создания полного массива кодированных байтов
* `Функция` Выпущен автономный плагин нативной среды libimagequant 2.17.0 и libpng 1.6.49 для AutoJs6 с обнаружением по контракту версии 1
* `Функция` Добавлены APK для одной ABI arm64-v8a, armeabi-v7a, x86 и x86_64, а также universal APK с четырьмя автономными libpngquant_bridge.so, по одной для каждой ABI, собранными с c++_static
* `Функция` Добавлены локализованные метаданные и полные материалы GPLv3, исходных лицензий, предложения исходного кода и воспроизводимой сборки
* `Исправление` Укреплен мост JNI с учетом stride, проверкой возвратов и размеров, чистой границей C для longjmp libpng и преобразованием исключений Java
* `Улучшение` Добавлены регрессионные JNI-тесты для четырех ABI, стабильные эталоны палитры и пикселей, детерминированный фаззинг некорректной разметки и проверка отпечатков исполняемых секций ELF после чистой сборки по `BUILD-SOURCE.md`
* `Улучшение` Добавлены готовый пример AutoJs6 для PNG в PNG, двуязычные руководства по параметрам, установке и устранению неполадок, а также защищенное отпечатками реальное сравнение с уменьшением примера на 70.03%, проверенное на четырех ABI
* `Улучшение` Добавлены проверки JVM и APK для метаданных, ABI, архитектуры ELF, происхождения NDK, экспортов JNI, статических зависимостей и лицензий
* `Улучшение` Имена публикуемых APK теперь содержат версию, вариант ABI и дайджест CRC32

##### Больше истории выпусков

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ru.md)

******

### Лицензия

******

Мост и дистрибутив libimagequant предоставляются по GPLv3 или более поздней версии. libpng сохраняет исходную лицензию. Статически скомпонованная среда выполнения LLVM C++ лицензируется по Apache License 2.0 с исключениями LLVM.

Каждый APK содержит `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` и `BUILD-SOURCE.md` в `assets/licenses/imagequant/`. Полный соответствующий нативный исходный код находится в `app/src/main/cpp/`.

******

### Структура ресурсов

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` содержит локализованные описания плагина; `plugin_instruction.md` содержит инструкции, отображаемые хостом. README и CHANGELOG генерируются из JSON-источников с помощью `.python/generate_markdown.py`, а полный CHANGELOG записывается в `app/src/main/assets/doc/`.

******

### Ссылки

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
