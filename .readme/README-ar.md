<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>وقت تشغيل أصلي لتكميم PNG في AutoJs6 يصغر ملفات PNG باستخدام libimagequant 2.17.0, محرك pngquant</p>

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

### اللغات (Languages)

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

### ما هذا

Image Quantization هي إضافة وقت تشغيل أصلية لتطبيق AutoJs6. تضم محرك التكميم libimagequant 2.17.0 (المحرك وراء pngquant) و libpng 1.6.49 داخل AutoJs6 حتى تتمكن النصوص البرمجية من تكميم صور PNG: تقليل عدد الألوان وحجم الملف بشكل كبير مع الحفاظ على نتيجة تكاد تكون دون فقد بصري. الإضافة نفسها لا تملك واجهة. بعد التثبيت والتمكين في مركز الإضافات, يستدعيها AutoJs6 تلقائيا عند الحاجة.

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

### أبرز الميزات

- تكميم PNG: يستخدم نفس محرك libimagequant 2.17.0 الموجود في pngquant لتحويل صور PNG كاملة الألوان إلى صور PNG بلوحة ألوان أصغر, مما يقلل الحجم غالبا بشكل ملحوظ.
- أداء أصلي: يعمل اللب كشفرة أصلية C/C++ عبر NDK, لذا فهو سريع ويضبط استهلاك الذاكرة.
- جميع المعماريات: إصدارات أحادية ABI لكل من arm64-v8a و armeabi-v7a و x86 و x86_64, إضافة إلى إصدار universal يحتوي على الأربعة كلها.
- بلا واجهة وبلا صيانة: لا تضيف الإضافة أيقونة تشغيل; يكفي تثبيتها وتمكينها, و AutoJs6 يكتشفها ويستدعيها عند الطلب.
- مفتوحة ومتوافقة: تأتي مع GPLv3 وتراخيص المصدر الأصلية وعرض الشفرة المقابلة ومواد بناء قابلة للتكرار.
- مقواة: يتحقق جسر JNI بصرامة من أحجام الإدخال و stride وقيم الإرجاع والأخطاء الأصلية, بحيث لا يمكن لإدخال مشوه أن يسقط عملية المضيف.

### كيف تعمل

يعثر AutoJs6 (المضيف) على هذه الإضافة عبر آلية الاكتشاف ويقرأ معلومات PluginInfo التي تعلن عنها (إصدار العقد, المحرك, المعماريات المدعومة, وغير ذلك). قبل كل طلب تكميم, يعيد المضيف التحقق من أن الإضافة مثبتة ومفعلة ومتوافقة الإصدار, وعندها فقط يحمل المكتبة الأصلية في عملية المضيف لتنفيذ الضغط. يحتفظ المضيف دائما بجسر Java, ولا يحمل إلا الحمولة التي تجتاز فحوص التوافق والثقة. ملاحظة: إذا كانت المكتبة الأصلية محملة في الذاكرة مسبقا ثم جرى تحديثها, أعد تشغيل AutoJs6 كي يسري التغيير.

### التثبيت والاستخدام

1. نزل حزمة APK من صفحة Releases. إن لم تكن متأكدا من معمارية جهازك فاختر إصدار universal; ولتنزيل أصغر اختر حزمة ABI الواحدة الخاصة بجهازك (arm64-v8a تناسب الغالبية العظمى من الهواتف الحديثة).
2. ثبت حزمة APK على جهازك. قد يطلب النظام السماح بتثبيت التطبيقات من مصادر غير معروفة.
3. افتح AutoJs6, ثم اذهب إلى مركز الإضافات, وابحث عن Image Quantization وفعله.
4. استدع تكميم PNG من نصك البرمجي بالطريقة التي يصفها توثيق AutoJs6. لا تملك الإضافة واجهة مستقلة; المضيف يدير كل شيء.
5. إذا حدثت الإضافة و AutoJs6 قيد التشغيل بالفعل, أعد تشغيل AutoJs6 كي تسري المكتبة الأصلية الجديدة.

### الأسئلة الشائعة

**ماذا تفعل هذه الإضافة فعليا?**

تمنح AutoJs6 تكميم PNG (ضغط مع فقد): تحول صور PNG كاملة الألوان إلى صور PNG بلوحة ألوان وتصغرها بوضوح مع الحفاظ على نتيجة تكاد تكون دون فقد بصري, بشكل مماثل لأداة سطر الأوامر pngquant.

**لماذا لا توجد واجهة بعد التثبيت?**

هذا حسب التصميم. هذه الإضافة مكون وقت تشغيل خالص بلا واجهة مستقلة; بعد التثبيت والتمكين في مركز الإضافات, يستدعيها AutoJs6 تلقائيا عندما يحتاجها النص البرمجي.

**أي حزمة APK ينبغي أن أنزل?**

عند الشك اختر universal (تحتوي على المعماريات الأربع). ولتنزيل أصغر اختر حزمة ABI الواحدة الخاصة بجهازك; ومعظم الهواتف الحديثة من نوع arm64-v8a.

**لم يسر التحديث. ماذا أفعل?**

إذا كان AutoJs6 قد حمل المكتبة الأصلية في الذاكرة قبل التحديث, أعد تشغيل AutoJs6 ثم حاول مجددا.

**أي إصدار من AutoJs6 أحتاج?**

تحتاج إلى AutoJs6 يكون رمز إصدار المضيف فيه 5239 أو أعلى. لن يحمل المضيف هذه الإضافة على الإصدارات الأقدم.

**ما الأذونات التي تطلبها, وهل هي آمنة?**

لا تملك الإضافة واجهة مستقلة وتوفر قدرة التكميم الأصلية فقط; ولا يحملها المضيف إلا بعد اجتياز فحوص التوافق والثقة. ثبتها فقط من مصدر موثوق (Releases الرسمية).

### التفاصيل التقنية

التفاصيل أدناه موجهة للمستخدمين المتقدمين والمطورين المدمجين; ولا يحتاجها الاستخدام العادي. تنشر الإضافة معلومات PluginInfo عبر ImageQuantPluginInfoService من خلال IPluginInfoProvider, ويكتشفها المضيف ويحملها وفق هذا العقد:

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

يحتفظ المضيف بجسر Java ولا يحمل الحمولة الأصلية في عمليته إلا بعد اجتياز فحوص التوافق والثقة.

**معماريات ABI المدعومة (معماريات الأجهزة)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

تبلغ حزمة APK أحادية ABI عن ABI واحد; وتبلغ حزمة universal عن الأربعة كلها. وعندما يحتاج APK Builder إلى إنشاء عدة معماريات, ثبت إصدار universal.

**سلوك وقت التشغيل**

لا تحتوي الإضافة على واجهة مستقلة. يكتشفها المضيف العادي عند الحاجة ويعيد فحص التثبيت والتمكين والإصدار لكل طلب. أعد تشغيل AutoJs6 بعد استبدال وحدة أصلية محملة مسبقا.

### البناء والتحقق

يبني كلا النوعين ويشغل اختبارات JVM ويفرض بوابات APK و ELF و JNI والبيانات الوصفية والتراخيص:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

يتطلب التحقق من حزمة Release APK القابلة للنشر أيضا ملف `sign.properties` المستبعد من Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### خارطة الطريق

يقدم الإصدار v1.0.1 بالفعل وقت تشغيل أصلي مستقر لتكميم PNG. يسرد الرابط أدناه اتجاهات اختيارية لاحقة (واجهة برمجة للنصوص, معاملات قابلة للضبط, الأداء, الاختبارات وغيرها); وتعكس حالة المربعات التقدم الحقيقي, والعناصر غير المحددة لا تعني أنها موجودة في الإصدار الحالي. انظر القائمة الكاملة:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### سجل الإصدارات

#### v1.0.2

###### 2026/09/13

* `إصلاح` تستخدم تواريخ الإصدارات تنسيقا إنجليزيا موحدا
* `تحسين` التحقق من إصدار حزم النشر وتوقيعها واكتمال متغيراتها قبل إنشاء ملفات التنزيل

#### v1.0.1

###### 2026/09/13

* `تحسين` تنظيم المزايا وخطوات التثبيت والأسئلة الشائعة وتوحيد إرشادات الاستخدام متعددة اللغات داخل التطبيق
* `تحسين` التحقق أثناء البناء من محاذاة صفحات 16 KB للمكتبات الأصلية ذات 64 بت, مع فحص عقد manifest وتقارير JSON

#### v1.0.0

###### 2026/08/31

* `ميزة` يضيف `OPTIONS_API_VERSION=4` آمنا للموارد: تفشل الحدود الافتراضية القابلة للضبط البالغة 16000000 بكسل و256 MiB من ذاكرة العمل الاضافية بتفاصيل نوعية قبل OOM; وتبلغ النتائج ذروة الذاكرة المحتسبة, كما يقطع الالغاء الصريح او ايقاف البرنامج النصي العمل الاصلي النشط
* `ميزة` إضافة إدخال وإخراج صحيحين لونيا عبر `OPTIONS_API_VERSION=3`: تحول صور Bitmap الشائعة وصور العتاد والنطاق اللوني الواسع إلى sRGB; ويتحكم `preserveAlpha` في tRNS أو الإخراج المعتم; ويكتب مدخل FileDescriptor الجديد PNG تدفقيا دون إنشاء مصفوفة كاملة من البايتات المشفرة
* `ميزة` الإصدار الأول: يجلب تكميم PNG (ضغط مع فقد) إلى AutoJs6, ويضم نفس محرك pngquant وهو libimagequant 2.17.0 مع libpng 1.6.49, ويكتشفه المضيف تلقائيا عبر العقد الإصدار 1
* `ميزة` يوفر إصدارات أحادية ABI لكل من arm64-v8a و armeabi-v7a و x86 و x86_64, إضافة إلى إصدار universal يضم المعماريات الأربع; وعند عدم التأكد من جهازك ثبت إصدار universal (يحمل كل إصدار أحادي ABI ملف libpngquant_bridge.so المقابل, ويضم إصدار universal مكتبة مستقلة مبنية بـ c++_static لكل ABI)
* `ميزة` يتضمن توثيقا محليا بكل اللغات المدعومة, إضافة إلى GPLv3 وتراخيص المصدر الأصلية وعرض الشفرة المقابلة ومواد بناء قابلة للتكرار
* `إصلاح` تقوية جسر JNI: يعالج صفوف الصورة التي تراعي stride بشكل صحيح, ويتحقق بصرامة من قيم الإرجاع والأحجام الأصلية, ويحصر longjmp في libpng ضمن حد C خالص, ويحول الأخطاء منخفضة المستوى إلى استثناءات Java كي لا يسبب الإدخال المشوه أي انهيار
* `تحسين` تضيف تغطية انحدار JNI لاربع بنيات ABI ومعايير ثابتة للوحة الالوان والبكسلات واختبار fuzz حتمي للتخطيطات غير الصالحة والتحقق من بصمات ELF وقت التشغيل بعد بناء نظيف مقابل `BUILD-SOURCE.md`
* `تحسين` تضيف مثال AutoJs6 جاهزا من PNG الى PNG وادلة ثنائية اللغة للمعلمات والتثبيت واستكشاف الاخطاء ومقارنة حقيقية محمية بالبصمات مع خفض 70.03% للعينة تم التحقق منه عبر اربع بنيات ABI
* `تحسين` إضافة مجموعة كاملة من بوابات JVM و APK تتحقق عند التحزيم من بيانات العقد الوصفية وقائمة ABI ومعمارية ELF ومصدر NDK وتصدير JNI والاعتماديات الثابتة ومواد الترخيص, مما يبقي كل إصدار متوافقا وموثوقا
* `تحسين` تتضمن أسماء حزم Release APK الآن الإصدار ومتغير ABI وملخص CRC32 للتحقق السريع عند التوزيع

##### لمزيد من سجل الإصدارات

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

### الترخيص

يتوفر الجسر وتوزيع libimagequant وفق GPLv3 أو إصدار لاحق. يحتفظ libpng بترخيصه الأصلي. ويخضع وقت تشغيل LLVM C++ المرتبط بشكل ثابت لرخصة Apache License 2.0 مع استثناءات LLVM.

تحتوي كل حزمة APK على `GPL-3.0.txt` و `libimagequant-COPYRIGHT` و `libpng-LICENSE` و `android-ndk-r26b-llvm-NOTICE` و `SOURCE-OFFER.md` و `BUILD-SOURCE.md` ضمن `assets/licenses/imagequant/`. توجد الشفرة المصدرية الأصلية الكاملة المقابلة في `app/src/main/cpp/`.

### بنية الموارد

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

يحتوي `strings.xml` على أوصاف الإضافة المترجمة; ويحتوي `plugin_instruction.md` على تعليمات الاستخدام التي يعرضها المضيف. يتم إنشاء README و CHANGELOG من مصادر JSON بواسطة `.python/generate_markdown.py`, وتكتب مخرجات CHANGELOG الكاملة في `app/src/main/assets/doc/`.

### الروابط

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
