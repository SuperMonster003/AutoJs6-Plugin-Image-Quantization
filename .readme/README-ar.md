<div align="center">

# Image Quantization

إضافة وقت تشغيل أصلية libimagequant 2.17.0 لتطبيق AutoJs6

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## اللغات

يتوفر ملف README هذا باللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالية

## مقدمة

توفر إضافة Image Quantization لتطبيق AutoJs6 وقت التشغيل الأصلي libimagequant 2.17.0 و libpng 1.6.49 لطلبات تكميم جودة PNG.

## عقد الإضافة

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

تنشر ImageQuantPluginInfoService معلومات PluginInfo عبر IPluginInfoProvider. يحتفظ المضيف بجسر Java ولا يحمل الوحدة الأصلية في عمليته إلا بعد اجتياز فحوص التوافق والثقة.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

تبلغ حزمة APK أحادية ABI عن ABI واحد. تبلغ حزمة universal عن الأنواع الأربعة ويوصى بها عندما يحتاج APK Builder إلى إنشاء عدة معماريات.

## البناء والتحقق

يبني كلا النوعين ويشغل اختبارات JVM ويفرض بوابات APK و ELF و JNI والبيانات الوصفية والتراخيص:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## سلوك وقت التشغيل

لا تحتوي الإضافة على واجهة مستقلة. يكتشفها المضيف العادي عند الحاجة ويعيد فحص التثبيت والتمكين والإصدار لكل طلب. أعد تشغيل AutoJs6 بعد استبدال وحدة أصلية محملة مسبقا.

## سجل الإصدارات

# v1.0.0

###### 2026/07/23

* `ميزة` إصدار إضافة وقت التشغيل الأصلية المستقلة libimagequant 2.17.0 و libpng 1.6.49 لتطبيق AutoJs6 مع اكتشاف العقد الإصدار 1
* `ميزة` إضافة حزم arm64-v8a و armeabi-v7a و x86 و x86_64 و universal التي تحتوي على libpngquant_bridge.so واحدة مستقلة مبنية مع c++_static
* `ميزة` تضمين بيانات وصفية محلية ومواد GPLv3 الكاملة وتراخيص المصدر وعرض الشفرة المصدرية وتعليمات البناء القابل للتكرار
* `إصلاح` تقوية جسر JNI بصفوف تراعي stride وفحص قيم الإرجاع والأحجام وحد C خالص لعملية longjmp في libpng وتحويل استثناءات Java
* `تحسين` إضافة بوابات JVM و APK للتحقق من البيانات الوصفية و ABI ومعمارية ELF ومصدر NDK وتصدير JNI والاعتماديات الثابتة ومواد الترخيص

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

## الترخيص

يتوفر الجسر وتوزيع libimagequant وفق GPLv3 أو إصدار لاحق. يحتفظ libpng بترخيصه الأصلي. ويخضع وقت تشغيل LLVM C++ المرتبط بشكل ثابت لرخصة Apache License 2.0 مع استثناءات LLVM.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## الروابط

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
