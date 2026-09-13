<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>为 AutoJs6 脚本提供 PNG 量化 (有损压缩) 能力的原生运行时插件, 内置 pngquant 同款引擎 libimagequant 2.17.0</p>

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

### 语言 (Languages)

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

### 这是什么

Image Quantization 是一个给 AutoJs6 使用的原生运行时插件. 它把 pngquant 背后的量化引擎 libimagequant 2.17.0 和 libpng 1.6.49 打包进 AutoJs6, 让脚本可以对 PNG 图片做量化 (有损压缩): 在肉眼几乎无损的前提下, 大幅减少颜色数量和文件体积. 插件本身没有界面, 安装并在插件中心启用后, 由 AutoJs6 在需要时自动调用.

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

### 功能亮点

- PNG 量化压缩: 使用与 pngquant 相同的 libimagequant 2.17.0 引擎, 把真彩色 PNG 转换为体积更小的调色板 PNG, 通常能显著减小文件大小.
- 原生高性能: 核心通过 NDK 以 C/C++ 原生代码运行, 处理速度快, 内存占用可控.
- 全架构覆盖: 提供 arm64-v8a, armeabi-v7a, x86, x86_64 单架构包, 以及一个包含全部四种架构的 universal 包.
- 零界面免打理: 插件不占用桌面入口, 装好并启用即可, 由 AutoJs6 按需发现和调用.
- 开源合规: 完整附带 GPLv3, 上游许可证, 对应源码获取方式和可复现构建材料.
- 安全加固: JNI 桥接层对输入尺寸, stride, 返回值和原生错误都做了严格校验, 异常输入不会拖垮宿主进程.

### 工作原理

AutoJs6 (宿主) 通过插件发现机制找到本插件, 读取它上报的 PluginInfo (契约版本, 引擎, 支持的架构等). 在每次量化请求前, 宿主都会重新确认插件已安装, 已启用且版本兼容, 校验通过后才把原生库加载进宿主进程完成压缩. 宿主侧始终保留 Java 桥接层, 只有通过兼容性与信任校验的载荷才会被加载. 提示: 如果插件已经被加载进内存后又更新了原生库, 需要重启 AutoJs6 才能生效.

### 安装与使用

1. 从 Releases 页面下载安装包. 不确定设备架构就选 universal 版本; 想要更小体积, 可按设备架构选择对应的单架构包 (arm64-v8a 适用于绝大多数现代手机).
2. 在设备上安装该 APK. 系统可能会提示允许安装未知来源应用.
3. 打开 AutoJs6, 进入插件中心, 找到 Image Quantization 并启用它.
4. 在脚本中按 AutoJs6 文档提供的方式调用 PNG 量化能力即可. 插件没有独立界面, 全程由宿主自动调度.
5. 若安装后升级了插件而 AutoJs6 已在运行, 请重启 AutoJs6 让新的原生库生效.

### 常见问题

**这个插件到底能做什么?**

它给 AutoJs6 增加 PNG 量化 (有损压缩) 能力: 把真彩色 PNG 转换为调色板 PNG, 在肉眼几乎无损的情况下明显减小体积, 效果类似命令行工具 pngquant.

**为什么装了却看不到任何界面?**

这是设计如此. 本插件是纯运行时组件, 不提供独立界面; 装好并在插件中心启用后, 由 AutoJs6 在脚本需要时自动调用.

**我应该下载哪个安装包?**

拿不准就选 universal (包含全部四种架构). 想让安装包更小, 可以按设备选单架构包; 大多数现代手机是 arm64-v8a.

**更新插件后没有生效怎么办?**

如果原生库在更新前已经被 AutoJs6 加载进内存, 请重启 AutoJs6 后再试.

**需要什么版本的 AutoJs6?**

需要宿主版本代码不低于 5239 的 AutoJs6. 版本过低时宿主不会加载本插件.

**会申请什么权限, 安全吗?**

插件不含独立界面, 只提供原生量化能力; 宿主仅在通过兼容性和信任校验后才加载它. 建议只从可信来源 (官方 Releases) 安装.

### 技术规格

以下信息面向进阶用户和二次开发者, 普通使用无需关心. 插件通过 ImageQuantPluginInfoService 经 IPluginInfoProvider 上报 PluginInfo, 宿主据此发现并按契约加载:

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

宿主保留 Java 桥接层, 仅在兼容性与信任校验通过后, 才把原生载荷加载进宿主进程.

**支持的 ABI (设备架构)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

单架构 APK 只上报一种 ABI; universal APK 上报全部四种 ABI. 当 APK Builder 需要生成多架构应用时, 建议安装 universal 版本.

**运行时行为**

插件不提供独立界面. 宿主按需发现插件, 并在每次量化请求前重新检查安装, 启用和版本状态. 如果已加载的原生载荷被替换, 请重启 AutoJs6.

### 构建与校验

构建两种变体, 运行 JVM 测试, 并执行 APK, ELF, JNI, 元数据和许可证门禁:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

可发布 Release APK 的校验还要求配置未纳入版本控制的 `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Roadmap (发展规划)

当前 v1.0.1 已经交付稳定的 PNG 量化原生运行时. 下面链接列出后续可选的增强方向 (脚本 API, 参数控制, 性能与测试等); 勾选状态代表真实进度, 未勾选项不代表当前版本已支持. 完整清单见:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### 发行历史

#### v1.0.2

###### 2026/09/13

* `修复` 版本日期保持统一的英文格式
* `优化` 发布下载文件生成前校验 APK 版本, 签名与完整变体集合

#### v1.0.1

###### 2026/09/13

* `优化` 整理功能说明, 安装步骤及常见问题, 并统一应用内多语言使用指引
* `优化` 构建阶段校验 64 位原生库的 16 KB 页大小对齐, 检查 manifest 契约并输出 JSON 报告

#### v1.0.0

###### 2026/08/31

* `新增` 加入资源安全的 `OPTIONS_API_VERSION=4`: 可配置的像素数与附加工作内存预算默认限制 16000000 像素和 256 MiB, 在 OOM 前返回带详情的类型化异常; 结果报告计入预算的峰值内存, 显式取消或宿主停止脚本会中断活动原生任务
* `新增` 加入色彩正确的 `OPTIONS_API_VERSION=3` 输入输出: 常见, 硬件与广色域 Bitmap 统一归一化为 sRGB; `preserveAlpha` 控制 tRNS 或不透明输出; FileDescriptor 入口流式写入 PNG, 无需构造完整编码字节数组
* `新增` 首个版本发布: 为 AutoJs6 带来 PNG 量化 (有损压缩) 能力, 内置 pngquant 同款引擎 libimagequant 2.17.0 与 libpng 1.6.49, 通过契约版本 1 被宿主自动发现
* `新增` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 四种单架构安装包, 以及一个包含全部四种架构的 universal 安装包; 拿不准设备架构时, 安装 universal 版本即可 (每个单架构包内含对应 ABI 的 libpngquant_bridge.so, universal 包为每种 ABI 各内置一个以 c++_static 构建的自包含库)
* `新增` 随包附带完整的多语言说明, GPLv3 与上游许可证, 对应源码获取方式以及可复现构建材料
* `修复` 加固 JNI 桥接层: 正确处理带 stride 的图像数据, 严格校验原生返回值与尺寸, 将 libpng 的 longjmp 限制在纯 C 边界内, 并把底层错误转换为 Java 异常, 避免异常输入导致崩溃
* `优化` 新增四 ABI JNI 回归覆盖, 稳定调色板与像素金标准, 确定性的畸形布局模糊测试, 以及对照 `BUILD-SOURCE.md` 的清理复建运行时 ELF 指纹校验
* `优化` 新增可直接运行的 PNG 到 PNG AutoJs6 示例, 中英文参数与安装排障指南, 以及经指纹门禁和四 ABI 验证的真实效果对比, 样例体积减少 70.03%
* `优化` 新增一整套 JVM 与 APK 自动化门禁, 在打包阶段校验契约元数据, ABI 清单, ELF 架构, NDK 来源, JNI 导出, 静态依赖与许可证资产, 确保每个发行包都合规可信
* `优化` Release 安装包文件名带上版本号, ABI 变体和 CRC32 校验码, 便于分发时快速核对

##### 更多发行历史可参阅

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hans.md)

### 许可证

桥接层和 libimagequant 发行内容使用 GPLv3 或更高版本授权. libpng 保留其上游许可证. 静态链接的 LLVM C++ 运行时使用带 LLVM 例外条款的 Apache License 2.0.

每个 APK 均包含 `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` 和 `BUILD-SOURCE.md`. 完整的对应原生源码位于 `app/src/main/cpp/`.

### 资源结构

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 提供插件描述本地化; `plugin_instruction.md` 提供宿主侧展示的插件说明. README 与 CHANGELOG 由 `.python/generate_markdown.py` 根据 JSON 源文件生成, 完整 CHANGELOG 输出到 `app/src/main/assets/doc/`.

### 相关链接

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
