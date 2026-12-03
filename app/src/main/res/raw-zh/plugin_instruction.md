Image Quantization 插件为 AutoJs6 提供 PNG 量化 (有损压缩): 在肉眼几乎看不出差别的前提下, 把真彩色 PNG 转换为颜色更少, 体积更小的调色板 PNG. 它使用 pngquant 所用的引擎 libimagequant, 没有独立界面, 由 AutoJs6 在需要时自动调用.

### 开始使用

1. 确认 AutoJs6 插件中心里本插件已启用.
2. 在脚本中调用 `images.quantizeToFile` 或 `images.quantize` 压缩 PNG, 示例见下文.

### 在脚本中使用

把图片量化后直接写入文件, 并查看实际质量与输出体积:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

需要先查看质量再决定是否保存时, 使用 `images.quantize`, 它返回编码后的字节:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` 设置调色板颜色数 (2 - 256), `maxQuality` 与 `minQuality` 设置质量区间 (0 - 100); 设置了 `minQuality` 而无法达到时会抛出异常.
- `speed` 取 1 - 10, 数值越小质量越高但耗时越长; `ditheringLevel` 取 0 - 1, 设置抖动强度.
- 以 PNG 格式且质量不为 100 调用 `images.save`, `images.compress` 等方法时, AutoJs6 也会使用本插件; `images.compress` 默认即为 PNG 与质量 60.
- MCP Server, Agent 与 `plugins.tools` 可以调用本插件提供的工具 `imagequant_quantize`, 选项与 `images.quantize` 相同.

### 运行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 插件没有界面与启动器图标, 不需要额外权限; 读写的图片文件由 AutoJs6 打开.

### 常见问题

**更新插件后仍在使用旧版本的原因**

量化引擎一旦加载就会随 AutoJs6 进程保留, 更新插件不会替换正在使用的旧版本. 完全退出并重新启动 AutoJs6 后, 新版本即可生效.

**量化时抛出异常的原因**

常见原因有: 本插件在插件中心被关闭或与 AutoJs6 不兼容; 图片超过 1600 万像素或所需内存超过 256 MiB; 设置了 `minQuality` 而颜色数不足以达到. 后两种情况可以调整 `maxPixels`, `maxMemoryBytes`, `maxColors` 或 `minQuality`.

全部选项与返回值见 [AutoJs6 文档 > 图像](https://supermonster003.github.io/AutoJs6-Documentation/#/image) 的 "保存与压缩" 一节, 其他信息见 [项目主页](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization).
