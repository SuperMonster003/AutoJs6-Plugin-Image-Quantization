<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>Нативный рантайм квантования PNG для AutoJs6, уменьшающий файлы PNG с помощью libimagequant 2.17.0, движка pngquant</p>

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

### Языки (Languages)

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

### Что это

Image Quantization - это нативный плагин среды выполнения для AutoJs6. Он встраивает libimagequant 2.17.0 (движок квантования, стоящий за pngquant) и libpng 1.6.49 в AutoJs6, чтобы скрипты могли квантовать изображения PNG: значительно уменьшать число цветов и размер файла, сохраняя визуально почти неотличимый результат. У самого плагина нет интерфейса. После установки и включения в центре плагинов AutoJs6 вызывает его автоматически при необходимости.

### Готовый пример и полное руководство

Поместите `input.png` рядом с примером, чтобы получить `output.quantized.png`. Скрипт выводит размеры до и после, достигнутое качество, ошибку квантования и пик дополнительной рабочей памяти. Полное руководство описывает выбор ABI, все параметры, поля результата и коды ошибок.

- [Готовый к запуску скрипт AutoJs6](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Полное руководство по квантованию PNG (английский)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Сравнение результата

Этот пример 1536x1024 обработан реальным JNI-путем x86_64 плагина с 256 цветами, speed 4, границами качества best effort и дизерингом 1.0. На x86_64 тест требует совпадения декодированных пикселей ARGB и показателей качества, допуская различия байтов сжатия системной zlib Android; четырех-ABI проверка также контролирует индексную структуру, степень сжатия и декодированную RGB-ошибку.

| Исходный truecolor PNG | PNG после квантования плагином |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="Исходный truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG после квантования плагином" width="480" /> |
| 2,416,557 байт, truecolor | 724,168 байт, палитра 256 цветов |

Файл уменьшен на `1,692,389` байт, или `70.03%`. Плагин сообщает качество `69` и ошибку `9.832701580618945`; SSIM декодированных пикселей равен `0.860355`, PSNR - `33.5517 dB`.

При масштабе 100% в гладком небе и размытой растительности заметно легкое зерно дизеринга, а некоторые низкоконтрастные текстуры сливаются. Контуры, кожура цитрусовых, глазурь, лен и древесная текстура остаются четкими. Это один реальный пример, а не обещанный коэффициент для любого изображения.

### Ключевые возможности

- Квантование PNG: тот же движок libimagequant 2.17.0, что и в pngquant, превращает полноцветные PNG в более компактные палитровые PNG, обычно заметно уменьшая размер файла.
- Нативная производительность: ядро выполняется как нативный код C/C++ через NDK, поэтому оно быстрое и сдерживает расход памяти.
- Все архитектуры: сборки для одной ABI arm64-v8a, armeabi-v7a, x86 и x86_64, а также одна сборка universal, содержащая все четыре.
- Без интерфейса и обслуживания: плагин не добавляет значок запуска; достаточно установить и включить его, и AutoJs6 обнаруживает и вызывает его по требованию.
- Инструмент плагина: начиная с AutoJs6 6.8.0 MCP, Agent и API скриптов plugins.tools вызывают imagequant_quantize, чтобы квантовать изображение или экран в PNG в рабочем каталоге; он работает в собственном процессе плагина с параметрами images.quantize.
- Открытость и соответствие: поставляется с GPLv3, исходными лицензиями, соответствующим предложением исходного кода и материалами воспроизводимой сборки.
- Усиленная защита: мост JNI строго проверяет размеры входных данных, stride, возвращаемые значения и нативные ошибки, поэтому некорректный ввод не может обрушить процесс хоста.

### Как это работает

AutoJs6 (хост) находит этот плагин через механизм обнаружения и читает объявленный им PluginInfo (версия контракта, движок, поддерживаемые архитектуры и т. д.). Перед каждым запросом квантования хост заново проверяет, что плагин установлен, включен и совместим по версии, и только затем загружает нативную библиотеку в процесс хоста для выполнения сжатия. Хост всегда сохраняет мост Java и загружает только тот модуль, который прошел проверки совместимости и доверия. Примечание: если нативная библиотека уже была загружена в память, а затем обновлена, перезапустите AutoJs6, чтобы изменения вступили в силу.

### Установка и использование

1. Скачайте APK со страницы Releases. Если вы не знаете архитектуру устройства, выберите сборку universal; для меньшего размера загрузки выберите сборку с одной ABI для вашего устройства (arm64-v8a подходит для подавляющего большинства современных телефонов).
2. Установите APK на устройство. Система может запросить разрешение на установку приложений из неизвестных источников.
3. Откройте AutoJs6, перейдите в центр плагинов, найдите Image Quantization и включите его.
4. Вызывайте квантование PNG из скрипта так, как описано в документации AutoJs6. У плагина нет отдельного интерфейса; всем управляет хост.
5. Если вы обновили плагин при уже запущенном AutoJs6, перезапустите AutoJs6, чтобы новая нативная библиотека вступила в силу.

### Частые вопросы

**Что этот плагин на самом деле делает?**

Он добавляет в AutoJs6 квантование PNG (сжатие с потерями): преобразует полноцветные PNG в палитровые и заметно уменьшает их, сохраняя визуально почти неотличимый результат, подобно утилите командной строки pngquant.

**Почему после установки нет интерфейса?**

Так и задумано. Это чистый компонент среды выполнения без отдельного интерфейса; после установки и включения в центре плагинов AutoJs6 вызывает его автоматически, когда это нужно скрипту.

**Какой APK скачивать?**

Если сомневаетесь, выбирайте universal (он содержит все четыре архитектуры). Для меньшего размера загрузки выберите сборку с одной ABI для вашего устройства; большинство современных телефонов - arm64-v8a.

**Обновление не вступило в силу. Что делать?**

Если AutoJs6 уже загрузил нативную библиотеку в память до обновления, перезапустите AutoJs6 и попробуйте снова.

**Какая версия AutoJs6 нужна?**

Нужен AutoJs6 с кодом версии хоста не ниже 5239. На более старых версиях хост не загрузит этот плагин.

**Какие разрешения он запрашивает и безопасно ли это?**

У плагина нет отдельного интерфейса, он предоставляет только нативную возможность квантования; хост загружает его лишь после проверок совместимости и доверия. Устанавливайте его только из доверенного источника (официальные Releases).

### Технические детали

Приведенные ниже сведения предназначены для опытных пользователей и интеграторов; для обычного использования они не нужны. Плагин публикует PluginInfo через ImageQuantPluginInfoService посредством IPluginInfoProvider, и хост обнаруживает и загружает его согласно этому контракту:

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

Хост сохраняет мост Java и загружает нативный модуль в свой процесс только после проверок совместимости и доверия.

**Поддерживаемые ABI (архитектуры устройств)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

APK с одной ABI сообщает одну ABI; universal APK сообщает все четыре. Когда APK Builder должен создавать несколько архитектур, установите сборку universal.

**Поведение среды выполнения**

У плагина нет отдельного интерфейса. Обычный хост обнаруживает его по запросу и проверяет установку, включение и версию для каждого запроса. Перезапустите AutoJs6 после замены уже загруженного нативного модуля.

### Сборка и проверка

Собирает оба варианта, запускает тесты JVM и применяет проверки APK, ELF, JNI, метаданных и лицензий:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Для проверки публикуемого Release APK также требуется исключенный из Git файл `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Дорожная карта

Версия v1.0.1 уже дает стабильный нативный рантайм квантования PNG. Ссылка ниже перечисляет необязательные будущие направления (API для скриптов, настраиваемые параметры, производительность, тестирование и другое); состояние флажков отражает реальный прогресс, а неотмеченные пункты не подразумевают наличия в текущем выпуске. См. полный список:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### История выпусков

#### v1.1.0

###### 2026/10/16

* `Функция` Инструмент плагина imagequant_quantize, чтобы MCP, Agent и API скриптов plugins.tools квантовали изображение или экран в палитровый PNG: параметры те же, что у images.quantize (quality / minQuality / maxQuality, maxColors, speed, ditheringLevel, posterizeBits, preserveAlpha), AutoJs6 записывает PNG в рабочий каталог, а результат сообщает его размер, достигнутое качество и ошибку квантования; квантование выполняется в собственном процессе плагина и отклоняет изображения больше 16 мегапикселей или требующие более 256 MiB рабочей памяти (требуется AutoJs6 6.8.0 или новее)
* `Зависимость` Добавлен AAR контракта инструментов плагинов AutoJs6 (версия контракта 1, собран из зафиксированной ревизии исходного кода AutoJs6, длина и SHA-256 проверены)

#### v1.0.4

###### 2026/10/05

* `Улучшение` Значки центра плагинов используют размеры, положение, светлые и тёмные изображения и круглые фоны, настроенные в Icon Studio, сохраняя исходники и параметры для воспроизведения
* `Улучшение` Значки в сведениях о приложении Android используют изображения и светлый и тёмный фон Icon Studio, сохраняя прозрачные изображения центра плагинов и существующие варианты значков лаунчера

#### v1.0.3

###### 2026/09/19

* `Исправление` Предупреждения чтения SDK XML v4 с AGP 9.1 и ошибочный запуск проверки выравнивания нативных библиотек APK при сборке модульных тестов JVM, устраненные общими плагинами сборки 1.8.3
* `Улучшение` Подняты compileSdk и targetSdk до 37 (Android 17); поведение плагина не зависит от нового целевого уровня

##### Больше истории выпусков

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ru.md)

### Лицензия

Мост и дистрибутив libimagequant предоставляются по GPLv3 или более поздней версии. libpng сохраняет исходную лицензию. Статически скомпонованная среда выполнения LLVM C++ лицензируется по Apache License 2.0 с исключениями LLVM.

Каждый APK содержит `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` и `BUILD-SOURCE.md` в `assets/licenses/imagequant/`. Полный соответствующий нативный исходный код находится в `app/src/main/cpp/`.

### Структура ресурсов

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` содержит локализованные описания плагина; `plugin_instruction.md` содержит инструкции, отображаемые хостом. README и CHANGELOG генерируются из JSON-источников с помощью `.python/generate_markdown.py`, а полный CHANGELOG записывается в `app/src/main/assets/doc/`.

### Ссылки

- [AutoJs6](https://supermonster003.github.io/AutoJs6-Documentation/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
