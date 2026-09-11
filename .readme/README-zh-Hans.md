<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>适用于 AutoJs6 的 libimagequant 2.17.0 原生运行时插件</p>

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

### 语言 (Languages)

******

当前 README.md 支持以下语言:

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

******

### 简介

******

AutoJs6 Image Quantization 插件提供 libimagequant 2.17.0 和 libpng 1.6.49 原生运行时, 用于处理 PNG 质量量化请求.

### 可运行示例与完整指南

把 `input.png` 与示例脚本放在同一目录即可生成 `output.quantized.png`; 脚本会打印压缩前后体积, 实际质量, 量化误差和峰值附加工作内存. 完整指南说明 ABI 选择, 所有参数, 返回字段与错误码.

- [可直接运行的 AutoJs6 脚本](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [PNG 量化完整指南](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.zh-Hans.md)

### 效果对比

下面是真实通过插件 x86_64 JNI 路径处理的 1536x1024 样例. 输出使用 256 色, speed 4, 尽力而为质量区间和 1.0 抖动. x86_64 逐字节锁定展示文件; 四 ABI 门禁同时验证索引结构, 压缩率及解码后 RGB 误差.

| 原始真彩色 PNG | 插件量化 PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="原始真彩色 PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="插件量化 PNG" width="480" /> |
| 2,416,557 字节, 真彩色 | 724,168 字节, 256 色调色板 |

文件减少 `1,692,389` 字节, 即 `70.03%`; 插件报告实际质量 `69`, 量化误差 `9.832701580618945`, 解码后像素 SSIM 为 `0.860355`, PSNR 为 `33.5517 dB`.

100% 查看时, 平滑天空与虚化植物中可见轻微抖动颗粒, 少数低对比纹理发生合并; 主体轮廓, 橙皮, 杯釉, 织物和木纹仍保持清楚. 这是单一样例而非对任意图片的压缩率承诺.

******

### 插件契约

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

ImageQuantPluginInfoService 通过 IPluginInfoProvider 发布 PluginInfo. 宿主保留 Java 桥接层, 并仅在兼容性和信任校验通过后将插件载荷加载到宿主进程.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

单 ABI APK 仅上报一个 ABI. universal APK 上报全部四种 ABI, 当 APK Builder 需要生成多架构应用时建议安装此版本.

******

### 构建与校验

******

构建两种变体, 运行 JVM 测试, 并执行 APK, ELF, JNI, 元数据和许可证门禁:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

可发布 Release APK 的校验还要求配置未纳入版本控制的 `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### 运行时行为

******

插件不提供独立界面. 普通宿主按需发现插件, 并在每次量化请求前重新检查安装, 启用和版本状态. 如果已加载的原生载荷被替换, 请重启 AutoJs6.

******

### 发行历史

******

# v1.0.1

###### 2026/09/11

* `优化` 构建阶段校验 64 位原生库的 16 KB 页大小对齐, 检查 manifest 契约并输出 JSON 报告

# v1.0.0

###### 2026/08/31

* `新增` 加入资源安全的 `OPTIONS_API_VERSION=4`: 可配置的像素数与附加工作内存预算默认限制 16000000 像素和 256 MiB, 在 OOM 前返回带详情的类型化异常; 结果报告计入预算的峰值内存, 显式取消或宿主停止脚本会中断活动原生任务
* `新增` 加入色彩正确的 `OPTIONS_API_VERSION=3` 输入输出: 常见, 硬件与广色域 Bitmap 统一归一化为 sRGB; `preserveAlpha` 控制 tRNS 或不透明输出; 新增 FileDescriptor 入口流式写入 PNG, 无需构造完整编码字节数组
* `新增` 发布适用于 AutoJs6 的独立 libimagequant 2.17.0 和 libpng 1.6.49 原生运行时插件, 支持契约版本 1 发现机制
* `新增` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK. 每个单 ABI APK 包含一个对应 ABI 的 libpngquant_bridge.so, universal APK 包含四个 ABI 载荷且每个 ABI 各有一个使用 c++_static 构建的自包含 libpngquant_bridge.so
* `新增` 打包本地化元数据及完整 GPLv3, 上游许可证, 对应源码提供说明和可复现构建材料
* `修复` 强化 JNI 桥接层, 支持含 stride 的输入行, 检查原生返回值和尺寸, 将 libpng longjmp 限制在纯 C 边界并转换 Java 异常
* `优化` 新增四 ABI JNI 回归覆盖, 稳定调色板与像素金标准, 确定性的畸形布局模糊测试, 以及对照 `BUILD-SOURCE.md` 的清理复建运行时 ELF 指纹校验
* `优化` 新增可直接运行的 PNG 到 PNG AutoJs6 示例, 中英文参数与安装排障指南, 以及经指纹门禁和四 ABI 验证的真实效果对比, 样例体积减少 70.03%
* `优化` 增加 JVM 和 APK 门禁, 校验契约元数据, ABI 库存, ELF 架构, NDK 来源, JNI 导出, 静态依赖和许可证资产
* `优化` 生成的 Release APK 文件名包含版本号/ABI 变体和 CRC32 摘要

##### 更多发行历史可参阅

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hans.md)

******

### 许可证

******

桥接层和 libimagequant 发行内容使用 GPLv3 或更高版本授权. libpng 保留其上游许可证. 静态链接的 LLVM C++ 运行时使用带 LLVM 例外条款的 Apache License 2.0.

每个 APK 均包含 `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` 和 `BUILD-SOURCE.md`. 完整的对应原生源码位于 `app/src/main/cpp/`.

******

### 资源结构

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 提供插件描述本地化; `plugin_instruction.md` 提供宿主侧展示的插件说明. README 与 CHANGELOG 由 `.python/generate_markdown.py` 根据 JSON 源文件生成, 完整 CHANGELOG 输出到 `app/src/main/assets/doc/`.

******

### 相关链接

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
