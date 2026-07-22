<div align="center">

# Image Quantization

适用于 AutoJs6 的 libimagequant 2.17.0 原生运行时插件

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## 语言

此 README 提供以下语言版本:

- 简体中文 [zh-Hans] # 当前
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

## 简介

AutoJs6 Image Quantization 插件提供 libimagequant 2.17.0 和 libpng 1.6.49 原生运行时, 用于处理 PNG 质量量化请求.

## 插件契约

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

ImageQuantPluginInfoService 通过 IPluginInfoProvider 发布 PluginInfo. 宿主保留 Java 桥接层, 并仅在兼容性和信任校验通过后将插件载荷加载到宿主进程.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

单 ABI APK 仅上报一个 ABI. universal APK 上报全部四种 ABI, 当 APK Builder 需要生成多架构应用时建议安装此版本.

## 构建与校验

构建两种变体, 运行 JVM 测试, 并执行 APK, ELF, JNI, 元数据和许可证门禁:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## 运行时行为

插件不提供独立界面. 普通宿主按需发现插件, 并在每次量化请求前重新检查安装, 启用和版本状态. 如果已加载的原生载荷被替换, 请重启 AutoJs6.

## 版本历史

# v1.0.0

###### 2026/07/23

* `功能` 发布适用于 AutoJs6 的独立 libimagequant 2.17.0 和 libpng 1.6.49 原生运行时插件, 支持契约版本 1 发现机制
* `功能` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK, 每个 APK 仅包含使用 c++_static 构建的自包含 libpngquant_bridge.so
* `功能` 打包本地化元数据及完整 GPLv3, 上游许可证, 对应源码提供说明和可复现构建材料
* `修复` 强化 JNI 桥接层, 支持含 stride 的输入行, 检查原生返回值和尺寸, 将 libpng longjmp 限制在纯 C 边界并转换 Java 异常
* `改进` 增加 JVM 和 APK 门禁, 校验契约元数据, ABI 库存, ELF 架构, NDK 来源, JNI 导出, 静态依赖和许可证资产

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hans.md)

## 许可证

桥接层和 libimagequant 发行内容使用 GPLv3 或更高版本授权. libpng 保留其上游许可证. 静态链接的 LLVM C++ 运行时使用带 LLVM 例外条款的 Apache License 2.0.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## 链接

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
