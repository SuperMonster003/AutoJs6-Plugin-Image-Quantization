يضيف مكون Image Quantization الإضافي إلى AutoJs6 تكميم PNG (ضغط مع فقدان): يحول ملفات PNG كاملة الألوان إلى PNG بلوحة ألوان بعدد ألوان أقل وحجم أصغر دون فرق يكاد يلحظ بالعين. يستخدم libimagequant, وهو المحرك الذي يعتمد عليه pngquant, وليست له واجهة مستقلة, ويستدعيه AutoJs6 تلقائيا عند الحاجة.

### البدء

1. تأكد من تفعيل هذا المكون في مركز الإضافات في AutoJs6.
2. استدع `images.quantizeToFile` أو `images.quantize` في سكربت لضغط ملف PNG. توجد أمثلة أدناه.

### الاستخدام في السكربتات

كمّم صورة واكتبها مباشرة في ملف, ثم تحقق من الجودة والحجم الناتجين:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

للتحقق من الجودة قبل تقرير الحفظ استخدم `images.quantize`, فهي تعيد البايتات المرمزة:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- يحدد `maxColors` عدد ألوان اللوحة (2 - 256), ويحدد `maxQuality` و `minQuality` نطاق الجودة (0 - 100); ويرمى استثناء إذا تعذر بلوغ `minQuality`.
- تتراوح قيمة `speed` بين 1 و 10, وكلما قلت ارتفعت الجودة وطال الوقت; وتتراوح `ditheringLevel` بين 0 و 1 وتحدد شدة التنقيط.
- يستخدم AutoJs6 هذا المكون أيضا عند استدعاء `images.save` و `images.compress` ونحوها بتنسيق PNG وجودة غير 100; والقيم الافتراضية لـ `images.compress` هي PNG وجودة 60.
- يمكن لـ MCP Server و Agent و `plugins.tools` استدعاء أداة هذا المكون `imagequant_quantize`, وخياراتها مثل خيارات `images.quantize`.

### المتطلبات

- Android 7.0 أو أحدث, و AutoJs6 6.8.0 أو أحدث.
- ليس للمكون واجهة ولا أيقونة في المشغل, ولا يحتاج إلى أذونات إضافية; ويفتح AutoJs6 ملفات الصور المقروءة والمكتوبة.

### الأسئلة الشائعة

**سبب استمرار استخدام الإصدار القديم بعد تحديث المكون**

بعد تحميل محرك التكميم يبقى في عملية AutoJs6, لذلك لا يستبدل تحديث المكون الإصدار المستخدم. أغلق AutoJs6 تماما ثم شغّله من جديد ليعمل الإصدار الجديد.

**سبب رمي استثناء أثناء التكميم**

من الأسباب الشائعة: هذا المكون معطل في مركز الإضافات أو غير متوافق مع AutoJs6; أو تتجاوز الصورة 16 مليون بكسل أو تحتاج إلى أكثر من 256 MiB من الذاكرة; أو ضبط `minQuality` لا يبلغه عدد الألوان. في الحالتين الأخيرتين عدّل `maxPixels` أو `maxMemoryBytes` أو `maxColors` أو `minQuality`.

راجع قسم "الحفظ والضغط" في [وثائق AutoJs6 > الصور](https://supermonster003.github.io/AutoJs6-Documentation/#/image) لجميع الخيارات والقيم المعادة, و [صفحة المشروع](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization) لمعلومات أخرى.
