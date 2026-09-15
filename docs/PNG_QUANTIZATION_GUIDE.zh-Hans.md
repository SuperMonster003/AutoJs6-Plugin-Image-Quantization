# AutoJs6 PNG 量化使用指南

本指南面向脚本作者, 覆盖插件安装, 可直接运行的脚本, 参数取舍和常见故障排查. Image Quantization 是无独立界面的运行时插件; 脚本实际调用的是 AutoJs6 的 `images` API.

## 使用前准备

1. 使用版本代码不低于 `5239` 的 AutoJs6.
2. 从本项目 Releases 下载插件 APK.
3. 不确定设备架构时安装 `universal`; 它包含全部四种 ABI.
4. 在 AutoJs6 插件中心启用 Image Quantization. 如果插件中心要求进程内加载授权, 仅对可信来源安装的插件授权.
5. 安装或升级插件后重启 AutoJs6. 已加载的原生库不能在同一进程内安全替换.

### 如何选择 ABI

| APK 标记 | 适用环境 | 建议 |
| --- | --- | --- |
| `arm64-v8a` | 绝大多数现代 Android 手机和平板 | 确认设备为 64 位 ARM 时优先选择 |
| `armeabi-v7a` | 较旧的 32 位 ARM 设备或必须运行 32 位进程的环境 | 仅在明确需要 32 位时选择 |
| `x86_64` | 64 位 x86 Android 模拟器 | 用于对应架构的模拟器 |
| `x86` | 32 位 x86 Android 模拟器 | 用于旧式 32 位模拟器 |
| `universal` | 不确定 ABI, 同时覆盖多架构, 或 APK Builder 需要多架构载荷 | 最稳妥, 但安装包较大 |

单架构 APK 必须与实际进程 ABI 匹配. 设备支持 64 位并不代表当前进程一定以 64 位运行; 无法确定时直接使用 `universal`.

## 五分钟快速开始

把 [png-quantization.js](../examples/png-quantization.js) 和一个名为 `input.png` 的文件放在同一目录, 然后用 AutoJs6 运行脚本. 脚本会生成 `output.quantized.png`, 并打印压缩前后体积, 节省比例, 实际质量, 量化误差和峰值附加工作内存.

核心调用如下:

```javascript
const result = images.quantizeToFile("./input.png", "./output.quantized.png", {
    maxColors: 256,
    speed: 4,
    minQuality: 0,
    maxQuality: 100,
    ditheringLevel: 1.0,
    posterizeBits: 0,
    preserveAlpha: true,
    maxPixels: 16000000,
    maxMemoryBytes: 256 * 1024 * 1024,
});

console.log(result.path);
console.log(result.size);
console.log(result.quality);
console.log(result.quantizationError);
console.log(result.peakWorkingMemoryBytes);
```

直接传入路径时, AutoJs6 会读取 PNG, 调用插件并把索引 PNG 流式写入目标文件. `quantizeToFile` 会按需创建目标文件的父目录, 不需要先把完整输出保存在 JavaScript 字节数组中.

如果确实需要字节数组, 使用 `images.quantize(imageOrPath, options)`. 它返回同样的质量指标, 并额外通过 `bytes` 提供 PNG 内容. 大图或只需保存文件时优先使用 `quantizeToFile`.

## 参数说明与取舍

| 参数 | 范围与默认值 | 影响与建议 |
| --- | --- | --- |
| `maxColors` | `2..256`, 默认 `256` | 调色板颜色上限. 越小通常文件越小, 但渐变和细微颜色更容易合并. 照片先用 256, 再尝试 128; 图标和像素画可以继续降低. |
| `speed` | `1..10`, 默认 `8` | 数字越小搜索越充分但越慢. `3..5` 适合发布质量, `8` 适合快速批处理, `10` 适合预览. |
| `quality` | `0..100`, 无独立默认快捷值 | 严格快捷参数, 等价于把 `minQuality` 和 `maxQuality` 设为同一值. 达不到时会失败; 不要把它当作普通压缩等级使用. |
| `minQuality` | `0..100`, 默认 `0` | 可接受质量下限. `0` 表示尽力而为并返回实际质量; 设置正数会启用严格门槛. |
| `maxQuality` | `0..100`, 默认 `100` | libimagequant 的质量上界. 必须不小于 `minQuality`. |
| `ditheringLevel` | `0.0..1.0`, 默认 `0.0` | 抖动可减轻渐变色带, 代价是细颗粒噪声和较大文件. 照片可从 `0.7..1.0` 尝试; 平面 UI 或像素画常用 `0..0.3`. |
| `posterizeBits` | `0..4`, 默认 `0` | 最低色阶位数约束, `0` 表示关闭. 只在刻意追求海报化或规则色阶时启用. |
| `preserveAlpha` | 布尔值, 默认 `true` | 保留透明度并按需写出 tRNS. 只有在确认透明像素可变为不透明时才设为 `false`. |
| `maxPixels` | 正整数, 默认 `16000000` | 输入像素预算. 用于在分配大量内存前拒绝异常或过大的图片. |
| `maxMemoryBytes` | 正整数, 默认 `268435456` | 插件附加工作内存预算, 默认 256 MiB. 先缩小图片通常比盲目提高预算更安全. |

### 推荐起点

- 照片和复杂插画: `maxColors=256`, `speed=4`, `minQuality=0`, `maxQuality=100`, `ditheringLevel=1.0`.
- 体积优先的网页素材: 从 `maxColors=128`, `speed=6`, `ditheringLevel=0.8` 开始, 然后目视检查渐变和肤色.
- 图标与平面 UI: 从 `maxColors=64`, `speed=4`, `ditheringLevel=0.0` 开始; 边缘出现色带时再逐步增加颜色或抖动.
- 必须拒绝低质量输出: 明确设置 `minQuality`, 同时准备处理 `PNG_QUANTIZATION_QUALITY_TOO_LOW`.

不要只比较字节数. 对每类真实素材固定一组代表图片, 同时观察平滑渐变, 半透明边缘, 小字号文字, 细线和肤色. `quality` 与 `quantizationError` 适合做自动化回归指标, 不能替代目视验收.

## 返回结果

`images.quantizeToFile` 返回:

- `path`: 实际输出路径.
- `size`: 写入的 PNG 字节数.
- `quality`: libimagequant 报告的实际质量, 范围 `0..100`.
- `quantizationError`: 量化误差; 越小通常越接近输入.
- `peakWorkingMemoryBytes`: 本次量化的峰值附加工作内存. 旧运行时不支持该指标时为 `-1`.

`images.quantize` 返回相同指标, 并以 `bytes` 返回 PNG 字节数组.

## 实际效果对比

下面两张 1536x1024 PNG 使用插件自身的 x86_64 JNI 路径生成和复核. 输入是真彩色 sRGB PNG; 输出参数为 `maxColors=256`, `speed=4`, `minQuality=0`, `maxQuality=100`, `ditheringLevel=1.0`, `posterizeBits=0`, `preserveAlpha=true`.

| 原始 PNG | 量化 PNG |
| --- | --- |
| ![原始市场静物样图](assets/market-source.png) | ![256 色量化市场静物样图](assets/market-quantized.png) |
| 2,416,557 字节, 真彩色 | 724,168 字节, 256 色调色板 |

输出减少 `1,692,389` 字节, 即 `70.03%`. 插件报告实际质量 `69`, 量化误差 `9.832701580618945`; ImageMagick 对解码后像素测得 SSIM `0.860355`, PSNR `33.5517 dB`. 在 100% 查看时, 平滑天空和虚化植物中可以看到轻微抖动颗粒, 少数低对比纹理发生合并; 主体轮廓, 橙皮, 杯釉, 织物和木纹仍保持清楚. 指标和文件 SHA-256 记录在 [样图说明](assets/README.md). 仪器测试在 x86_64 上要求解码后的 ARGB 像素, 质量和量化误差完全一致. Android 系统 zlib 的版本差异可能产生不同的无损压缩字节, 因此上述字节数与哈希用于标识仓库中的样图文件. 四个 ABI 均须通过索引 PNG 结构, 至少 65% 的体积下降, 质量与误差范围及解码后逐像素平均 RGB 误差检查.

## 常见故障排查

### 安装后没有界面

这是正常行为. 插件没有桌面入口; 在 AutoJs6 插件中心启用后, 由 `images` API 按需发现和加载.

### `PLUGIN_NOT_FOUND`

插件未安装, 安装到了其他用户/工作资料空间, 或包被系统移除. 从可信 Releases 重新安装, 再回到插件中心确认可见.

### `PLUGIN_DISABLED` 或 `IN_PROCESS_TRUST_REQUIRED`

在插件中心启用插件并完成可信加载授权. 不要授权来源不明的 APK.

### `HOST_VERSION_TOO_LOW`

当前 AutoJs6 版本代码低于 `5239`. 升级宿主后重新运行脚本.

### `ABI_NOT_SUPPORTED` 或 `NATIVE_ABIS_MISMATCH`

安装包与实际进程 ABI 不匹配. 换装对应单架构包; 无法确定时安装 `universal`. APK Builder 需要多架构载荷时也应使用 `universal`.

### `OPTIONS_API_UNSUPPORTED`, `QUANTIZATION_RESULT_API_UNSUPPORTED`, `COLOR_IO_API_UNSUPPORTED` 或 `RESOURCE_CONTROL_API_UNSUPPORTED`

插件版本早于脚本所需能力. 安装最新插件并彻底重启 AutoJs6. 不应通过删除新参数来掩盖资源控制能力缺失.

### `PLUGIN_CHANGED_RESTART_REQUIRED`

插件在当前 AutoJs6 进程已经加载后又被更新. 保存脚本, 完全退出并重启 AutoJs6.

### `PNG_QUANTIZATION_QUALITY_TOO_LOW`

输入无法在当前颜色数下满足显式质量下限. 可把 `minQuality` 降低或设为 `0`, 增加 `maxColors`, 或保留原图. `quality: 80` 等价于严格的 `minQuality=80` 和 `maxQuality=80`, 因此尤其容易触发此错误.

### `PNG_QUANTIZATION_RESOURCE_LIMIT`

输入超过 `maxPixels`, 或预计附加内存超过 `maxMemoryBytes`. 优先缩小分辨率或拆分任务; 只有确认设备内存充足时才提高预算. 错误对象会报告实际像素数、预计内存和配置上限.

### `PNG_QUANTIZATION_CANCELLED`

脚本停止、运行时退出或调用被主动取消. 这是可预期的中断结果, 不表示原生崩溃.

### `NATIVE_LIBRARY_INVALID`, `NATIVE_LIBRARY_LOAD_FAILED` 或 `RUNTIME_PROBE_MISMATCH`

APK 可能损坏、架构不匹配、来源不可信, 或旧载荷仍驻留内存. 核对发行文件, 重新安装正确 ABI 或 universal 版本并重启. 若仍复现, 提交完整错误码、设备 ABI、AutoJs6 版本和插件版本, 不要只截取最后一行异常.

### 输出路径或 I/O 错误

确认路径位于脚本可写目录, 输入确实是可解码图片, 文件没有被其他任务占用. 在受分区存储限制的公共目录中, 使用 AutoJs6 已授权的路径或系统文件选择器授予的访问权.

## 升级脚本的兼容策略

- 只需旧式 PNG 压缩时, 数字 `quality` 路径仍保持兼容.
- 新脚本优先使用具名选项, 并把 `minQuality` 省略或设为 `0`, 读取返回的实际质量后自行决定是否替换原图.
- 大图优先使用 `quantizeToFile`, 同时保留默认像素和内存预算.
- 批处理时逐项记录源文件大小、输出大小、实际质量和错误码, 便于定位特定素材而不是重跑整批任务.
