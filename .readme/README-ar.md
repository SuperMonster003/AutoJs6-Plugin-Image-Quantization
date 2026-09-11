<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>إضافة وقت تشغيل أصلية libimagequant 2.17.0 لتطبيق AutoJs6</p>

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

### اللغات (Languages)

******

يدعم README.md الحالي اللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالي

******

### مقدمة

******

توفر إضافة Image Quantization لتطبيق AutoJs6 وقت التشغيل الأصلي libimagequant 2.17.0 و libpng 1.6.49 لطلبات تكميم جودة PNG.

### مثال قابل للتشغيل ودليل كامل

ضع `input.png` بجانب المثال لإنشاء `output.quantized.png`. يطبع النص الحجم قبل المعالجة وبعدها والجودة المحققة وخطأ التكميم وذروة ذاكرة العمل الإضافية. يغطي الدليل الكامل اختيار ABI وكل الخيارات وحقول النتيجة ورموز الخطأ.

- [نص AutoJs6 جاهز للتشغيل](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [دليل تكميم PNG الكامل (بالإنجليزية)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### مقارنة النتيجة

عولج هذا المثال 1536x1024 عبر مسار JNI الحقيقي x86_64 للإضافة باستخدام 256 لونا و speed 4 وحدود جودة بأفضل جهد وتشويشا 1.0. يثبت x86_64 الملف المعروض بايتا ببايت; كما تتحقق بوابة البنيات الأربع من البنية المفهرسة ونسبة الضغط وخطأ RGB بعد فك الترميز.

| PNG أصلي truecolor | PNG مكمم بواسطة الإضافة |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="PNG أصلي truecolor" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG مكمم بواسطة الإضافة" width="480" /> |
| 2,416,557 بايت, truecolor | 724,168 بايت, لوحة 256 لونا |

انخفض الملف بمقدار `1,692,389` بايت, أي `70.03%`. أبلغت الإضافة عن جودة `69` وخطأ `9.832701580618945`; وبلغ SSIM للبكسلات المفكوكة `0.860355` و PSNR مقدار `33.5517 dB`.

عند عرض 100% تظهر حبيبات تشويش خفيفة في السماء الناعمة والنباتات غير المركزة وتندمج بعض الخامات منخفضة التباين. تبقى الحواف وقشر الحمضيات وطلاء الخزف والكتان وعروق الخشب واضحة. هذا مثال حقيقي واحد وليس نسبة مضمونة لكل صورة.

******

### عقد الإضافة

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

تنشر ImageQuantPluginInfoService معلومات PluginInfo عبر IPluginInfoProvider. يحتفظ المضيف بجسر Java ولا يحمل الوحدة الأصلية في عمليته إلا بعد اجتياز فحوص التوافق والثقة.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

تبلغ حزمة APK أحادية ABI عن ABI واحد. تبلغ حزمة APK universal عن الأنواع الأربعة ويوصى بها عندما يحتاج APK Builder إلى إنشاء عدة معماريات.

******

### البناء والتحقق

******

يبني كلا النوعين ويشغل اختبارات JVM ويفرض بوابات APK و ELF و JNI والبيانات الوصفية والتراخيص:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

يتطلب التحقق من حزمة Release APK القابلة للنشر أيضا ملف `sign.properties` المستبعد من Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### سلوك وقت التشغيل

******

لا تحتوي الإضافة على واجهة مستقلة. يكتشفها المضيف العادي عند الحاجة ويعيد فحص التثبيت والتمكين والإصدار لكل طلب. أعد تشغيل AutoJs6 بعد استبدال وحدة أصلية محملة مسبقا.

******

### سجل الإصدارات

******

# v1.0.1

###### 2026/09/11

* `تحسين` التحقق أثناء البناء من محاذاة صفحات 16 KB للمكتبات الأصلية ذات 64 بت, مع فحص عقد manifest وتقارير JSON

# v1.0.0

###### 2026/08/31

* `ميزة` يضيف `OPTIONS_API_VERSION=4` آمنا للموارد: تفشل الحدود الافتراضية القابلة للضبط البالغة 16000000 بكسل و256 MiB من ذاكرة العمل الاضافية بتفاصيل نوعية قبل OOM; وتبلغ النتائج ذروة الذاكرة المحتسبة, كما يقطع الالغاء الصريح او ايقاف البرنامج النصي العمل الاصلي النشط
* `ميزة` إضافة إدخال وإخراج صحيحين لونيا عبر `OPTIONS_API_VERSION=3`: تحول صور Bitmap الشائعة وصور العتاد والنطاق اللوني الواسع إلى sRGB; ويتحكم `preserveAlpha` في tRNS أو الإخراج المعتم; ويكتب مدخل FileDescriptor الجديد PNG تدفقيا دون إنشاء مصفوفة كاملة من البايتات المشفرة
* `ميزة` إصدار إضافة وقت التشغيل الأصلية المستقلة libimagequant 2.17.0 و libpng 1.6.49 لتطبيق AutoJs6 مع اكتشاف العقد الإصدار 1
* `ميزة` إضافة حزم APK أحادية ABI لكل من arm64-v8a و armeabi-v7a و x86 و x86_64, إضافة إلى حزمة APK universal تحتوي على أربع وحدات libpngquant_bridge.so مستقلة مبنية مع c++_static, واحدة لكل ABI
* `ميزة` تضمين بيانات وصفية محلية ومواد GPLv3 الكاملة وتراخيص المصدر وعرض الشفرة المصدرية وتعليمات البناء القابل للتكرار
* `إصلاح` تقوية جسر JNI بصفوف تراعي stride وفحص قيم الإرجاع والأحجام وحد C خالص لعملية longjmp في libpng وتحويل استثناءات Java
* `تحسين` تضيف تغطية انحدار JNI لاربع بنيات ABI ومعايير ثابتة للوحة الالوان والبكسلات واختبار fuzz حتمي للتخطيطات غير الصالحة والتحقق من بصمات ELF وقت التشغيل بعد بناء نظيف مقابل `BUILD-SOURCE.md`
* `تحسين` تضيف مثال AutoJs6 جاهزا من PNG الى PNG وادلة ثنائية اللغة للمعلمات والتثبيت واستكشاف الاخطاء ومقارنة حقيقية محمية بالبصمات مع خفض 70.03% للعينة تم التحقق منه عبر اربع بنيات ABI
* `تحسين` إضافة بوابات JVM و APK للتحقق من البيانات الوصفية و ABI ومعمارية ELF ومصدر NDK وتصدير JNI والاعتماديات الثابتة ومواد الترخيص
* `تحسين` تتضمن أسماء حزم Release APK الآن الإصدار ومتغير ABI وملخص CRC32

##### لمزيد من سجل الإصدارات

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

******

### الترخيص

******

يتوفر الجسر وتوزيع libimagequant وفق GPLv3 أو إصدار لاحق. يحتفظ libpng بترخيصه الأصلي. ويخضع وقت تشغيل LLVM C++ المرتبط بشكل ثابت لرخصة Apache License 2.0 مع استثناءات LLVM.

تحتوي كل حزمة APK على `GPL-3.0.txt` و `libimagequant-COPYRIGHT` و `libpng-LICENSE` و `android-ndk-r26b-llvm-NOTICE` و `SOURCE-OFFER.md` و `BUILD-SOURCE.md` ضمن `assets/licenses/imagequant/`. توجد الشفرة المصدرية الأصلية الكاملة المقابلة في `app/src/main/cpp/`.

******

### بنية الموارد

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

يحتوي `strings.xml` على أوصاف الإضافة المترجمة; ويحتوي `plugin_instruction.md` على تعليمات الاستخدام التي يعرضها المضيف. يتم إنشاء README و CHANGELOG من مصادر JSON بواسطة `.python/generate_markdown.py`, وتكتب مخرجات CHANGELOG الكاملة في `app/src/main/assets/doc/`.

******

### الروابط

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
