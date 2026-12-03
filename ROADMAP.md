# AutoJs6 Image Quantization Roadmap

> 本项目已于 2026-12 停止维护, 以下未勾选的条目没有实施.

本文档是插件从 "可用的 PNG 量化原生运行时" 走向 "可精细控制, 可验证, 易集成" 的执行清单. 每一项只有在代码, 测试和可验证的验收条件同时完成后才可勾选.

关联记录 (2026-10-15): MCP Server 插件路线图 (`D:/idea-projects/AutoJs6-Plugin-MCP-Server/ROADMAP.md`) 的 P12 选定本插件为插件自描述工具契约的首批试点. 本插件目前没有自己的服务进程 (量化由宿主经 `PngQuantBridge` 加载进宿主进程运行), 因此需要先新增一个在插件进程运行的工具服务, 再声明量化工具 (输入图片, 输出 PNG 由宿主写入工作目录), 用于验证二进制输出; 宿主进程内现有的加载路径与脚本 API 保持不变 (决策 D36 / D41). 已于 2026-10-16 在 M7 落地 (版本 1.1.0).

## 状态与边界

- `[x]`: 已在当前仓库实现并验证.
- `[ ]`: 尚未完成; 括号中的 `插件` / `宿主` / `API` 表示主要落点.
- 原生桥接层 (`app/src/main/cpp/`) 与 `.so` 载荷位于本仓库; 面向脚本的 JS API 由配套的 AutoJs6 宿主提供 (JNI 绑定到宿主类 `org.autojs.autojs.runtime.api.PngQuantBridge`). 跨仓库任务只有在两侧代码与联合验证同时完成后才可勾选.
- 必选契约或不向后兼容的原生 ABI 变化必须同步更新 `runtimeProbe` 与 `PNGQ_RUNTIME_ABI_VERSION`, 并在 `requiredHostVersionCode` 上体现最低宿主版本. 可选且向后兼容的 JNI 扩展通过独立能力版本协商, 不替换旧宿主仍需的基础 ABI.

## M0: 基线 (v1.0.0 已交付)

- [x] (插件) 原生量化入口 `nativeQuantize(Bitmap, quality) -> byte[]`: 接受 RGBA_8888 Bitmap, 通过 libimagequant 2.17.0 量化, 并用 libpng 1.6.49 编码为索引 (调色板) PNG 字节数组.
- [x] (插件) 原生探测入口 `nativeProbe() -> String`: 返回 `libimagequant`, `libpng`, `nativeAbi`, `stl` 组成的运行时指纹, 并以 `static_assert` 锁定 libpng 版本与 ABI 版本.
- [x] (插件) JNI 加固: 空指针, 像素格式, 尺寸与像素数溢出, 行 stride, 行偏移溢出, 调色板数量与输出大小均有边界检查; libpng 错误经 `PngMemoryEncoder` 限制在纯 C 的 longjmp 边界内, 底层错误统一转换为 Java 异常, 并单独处理 `bad_alloc`.
- [x] (发布) 提供 arm64-v8a, armeabi-v7a, x86, x86_64 单架构 APK 与包含四种 ABI 的 universal APK, 每个 ABI 各有一个以 `c++_static` 构建的自包含 `libpngquant_bridge.so`.
- [x] (发布) JVM 与 APK 门禁校验契约元数据, ABI 库存, ELF 架构, NDK 来源, JNI 导出, 静态依赖与许可证资产; Release APK 文件名含版本, ABI 变体与 CRC32 摘要.
- [x] (发布) 打包完整 GPLv3, 上游许可证, 对应源码提供说明与可复现构建材料.

验收条件: 宿主可发现并加载插件, 脚本可对 RGBA_8888 Bitmap 完成一次 PNG 量化并拿到有效索引 PNG 字节数组; 任一异常输入都以类型化 Java 异常返回而不使宿主进程崩溃.

## M1: 可控的量化参数 API

当前实现把 `speed` 固定为 8, `max_colors` 固定为 256, 且把 `quality` 同时用作最小值与最大值. 本里程碑把这些 libimagequant 能力开放给脚本.

- [x] (插件) 新增兼容扩展入口 `nativeQuantizeWithOptions`, 暴露 `maxColors` (2-256) 参数, 替代参数化路径中硬编码的 256, 并在原生边界钳制越界值.
- [x] (插件) 暴露 `speed` (1-10) 参数, 替代参数化路径中硬编码的 8, 在速度与质量之间可权衡. 注: 随仓库固定的 libimagequant 2.17.0 实际上限是 10, 不是 11.
- [x] (插件) 将参数化入口的 `quality` 拆分为独立的 `minQuality` 与 `maxQuality` (0-100), 对应 `liq_set_quality(attr, min, max)`; 保留 `nativeQuantize(Bitmap, quality)` 作为向后兼容入口, 其默认颜色数, 速度, 质量, 抖动与 posterize 设置保持 v1.0.0 语义.
- [x] (插件) 暴露抖动强度 `ditheringLevel` (0.0-1.0) 与 `posterizeBits` (0-4, 其中 0 表示关闭), 分别对应 `liq_set_dithering_level` 与 `liq_set_min_posterization`.
- [x] (API/宿主) 宿主已为 `images.save`, `images.saveImage`, `images.compress` 与 `images.compressToBytes` 提供带默认值的 `PngQuantizationOptions` 具名参数对象; 数字 `quality` 与省略参数的路径保持 v1.0.0 行为, 选项对象仅在插件声明 `OPTIONS_API_VERSION>=1` 后开放.
- [x] (测试) 参数矩阵覆盖: 旧入口等价性, 参数上下界钳制, 质量区间错误, 非有限抖动值, 能力元数据和调色板预算均已有仪器测试; 已在 G8441 (Android 9 / API 28, arm64-v8a) 上通过 `connectedDebugAndroidTest` 执行全部 5 项测试.

M1 具名参数扩展由元数据 `org.autojs.plugin.imagequant.OPTIONS_API_VERSION>=1` 声明; 当前插件因继续实现 M2 结果扩展而发布 version 2. 基础探针仍为 `nativeAbi=1`, 最低宿主仍为 5239, 因而尚未实现 options API 的旧宿主可继续调用原有入口; version 1 宿主仍可使用 M1 参数入口, 只有识别 version 2 的宿主才开放 M2 结果接口.

验收条件: 脚本可显式指定颜色数, 速度, 质量区间与抖动并得到符合预期的输出; 不传任何参数时输出与 v1.0.0 完全一致.

## M2: 质量策略与失败回退

M1 的显式 `quality` 同时充当质量下限与上限. M2 保留该严格快捷语义, 同时让未指定下限的具名参数采用尽力而为策略, 并为需要自行判断替换策略的脚本提供指标结果.

- [x] (插件) 采用 pngquant 惯用的回退语义: 未显式提供 `quality` 或 `minQuality` 时默认 `minQuality = 0`; 显式 `quality` 继续作为 `minQuality == maxQuality` 的严格快捷值, 显式下限无法满足时才失败.
- [x] (插件/API) 新增 `nativeQuantizeWithResult` 与脚本 `images.quantize(image, options?)`, 返回 PNG 字节, 大小, 实际质量与量化误差. 原生层优先读取 `liq_get_quantization_quality` / `liq_get_quantization_error`; fast speed 尚未生成量化阶段指标时, 在 remap 后读取对应 remapping 指标, 避免返回未知值.
- [x] (插件) 为 "未达到质量下限" 提供 `PngQuantBridge.QualityTooLowException`, 并以稳定错误码 `PNG_QUANTIZATION_QUALITY_TOO_LOW` 与 I/O 或内部失败区分.
- [x] (测试) 以 `maxColors = 2` 配合 `minQuality = maxQuality = 100` 构造无法满足场景, 同时验证 `minQuality = 0` 返回有效指标, 严格模式返回专用异常; 插件 6 项仪器测试及宿主跨 APK 闭环已在 G8441 (Android 9 / API 28, arm64-v8a) 上通过.

插件通过 `OPTIONS_API_VERSION=2` 协商 M2 结果能力; version 1 仍表示仅支持 M1 具名参数. `nativeAbi` 与最低宿主版本保持不变, 已有保存和压缩方法的返回类型及数字质量路径均保持兼容.

验收条件: 对无法满足质量下限的图像, 默认路径返回尽力而为的结果并附带实际质量, 显式严格模式返回可区分的类型化错误.

## M3: 输入输出与色彩正确性

- [x] (插件) 通过 Android `Bitmap.getPixels` 将 `ARGB_8888`, `RGB_565`, `ALPHA_8`, `RGBA_F16` 与带色域的 Bitmap 统一转换为非预乘 sRGB RGBA; `Config.HARDWARE` 会自动复制为可读的 `ARGB_8888`, 调用方无需预处理.
- [x] (插件/API) 新增调用方持有的 `FileDescriptor` 直写入口与脚本 `images.quantizeToFile(image, path, options?)`; libpng 写回调直接推进描述符当前偏移且不关闭描述符, 不再构造完整 PNG `byte[]`.
- [x] (插件) 输入采用 Android 平台的 sRGB `getPixels` 语义并向 libimagequant 传入 gamma 0.0 (其 sRGB 默认值 0.45455); 输出 PNG 显式写入 `sRGB` 感知渲染意图块, 文档同步说明该归一化策略.
- [x] (插件/API) `PngQuantizationOptions.preserveAlpha` 默认保留旧行为; 设为 `false` 时原生输入与调色板强制不透明且不写 `tRNS`, 保留时按量化调色板 alpha 正确写入 `tRNS`.
- [x] (测试) 透明/半透明、RGB_565、ALPHA_8、RGBA_F16 Display P3、硬件 Bitmap、sRGB/tRNS 块、alpha 丢弃及文件描述符所有权均已有仪器测试; 插件 10 项测试与宿主跨 APK v3 闭环已在 G8441 (Android 9 / API 28, arm64-v8a) 上通过.

插件通过 `OPTIONS_API_VERSION=3` 协商 M3 色彩、alpha 与文件输出能力; version 1/2 入口与结果类型保持不变, `nativeAbi=1` 和最低宿主版本 5239 也不变. 只有识别 version 3 的宿主才调用新增 JNI 扩展, 因而旧宿主仍可继续使用 M0-M2 能力.

验收条件: 常见 Bitmap 配置无需调用方预处理即可量化; 带透明度的图像输出正确, 且提供不经完整内存缓冲的输出通道.

## M4: 大图, 性能与资源安全

- [x] (插件) 为超大图像设定可配置的像素数 / 内存上限, 在预算内明确拒绝而非触发 OOM.
- [x] (插件/API) 为长耗时量化提供取消入口, 使宿主可在脚本停止时及时中断.
- [x] (测试) 建立可提交的基准 (不同分辨率, 速度档与颜色数), 记录耗时与峰值内存, 作为回归基线.
- [x] (发布) 将关键基准纳入 CI 报告, 对显著回归给出告警.

插件通过 `OPTIONS_API_VERSION=4` 增加默认 16000000 像素与 256 MiB 附加工作内存预算. JNI 对 Java 像素数组, ART 可能产生的完整数组副本, RGBA / 索引缓冲, libimagequant 与 libpng 分配进行保守计量; 超限返回带原因和预算详情的类型化错误. 显式取消令牌贯穿像素转换, 直方图, 量化, 重映射和 PNG 输出, 宿主在脚本退出时会取消其全部活动量化.

可提交基准固定在 API 33 x86_64 `pixel_6_pro` 模拟器, 覆盖 640x360, 1280x720 与 1920x1080 的多组速度档和颜色数, 并记录耗时, 峰值工作内存与输出字节数. CI 安装后先执行一次不计入报告的完整矩阵预热, 再在不重装 APK 的情况下采集稳态数据; 提交基线检查单项耗时回归不超过 40%, 内存回归不超过 10%, 同时要求输出大小一致. 2026/08/31 的稳态复测六组耗时为基线的 -4.3% 至 +20.7%, 峰值内存和输出大小全部一致. G8441 真机仪器测试也验证了预算拒绝与运行中取消的有界返回.

验收条件: 在设定预算内, 大图量化不会导致宿主 OOM; 取消请求能在有界时间内返回; 基准数据可复现并纳入 CI.

## M5: 测试, 诊断与可复现构建

- [x] (测试) 为 JNI 桥接层补齐真机 / 模拟器仪器测试, 覆盖四种 ABI 的量化与探测闭环.
- [x] (测试) 建立金标准回归: 固定输入 + 固定参数产出稳定的调色板与像素指纹, 防止上游或编译器变化悄悄改变结果.
- [x] (测试) 对畸形与边界输入 (0 尺寸, 超大尺寸, 异常 stride, 非法格式) 做模糊/属性测试, 确认全部走类型化异常.
- [x] (发布) 在 CI 中执行一次可复现构建校验, 比对与随包 `BUILD-SOURCE.md` 一致的产物指纹.

常规验证流水线现按真实进程 ABI 运行四路闭环: Linux x86 / x86_64 模拟器与 macOS arm64 模拟器上的 armeabi-v7a / arm64-v8a. 目标 APK 和无原生库的测试 APK 都通过 `adb install --abi` 固定进程位数, JNI 再返回其编译 ABI 供断言, 同时校验运行时探针和实际量化结果. 本地复核使用 API 29 x86, API 33 x86_64 与同时支持 32/64 位的 G8441 真机, 四路各 3 项测试全部通过.

固定 24x16 输入在四种 ABI 上得到同一组金标准: 规范化 RGBA 调色板 SHA-256 为 `97902ba95b62ab083d2887bae7936f323084937bfd79f5e42401ccf13cfaeb64`, 解压后的索引像素 SHA-256 为 `9dd86eef5de991b5e0bcc83d5f640a7559a948787857ff04bd3b8766c766232b`. 布局诊断与生产量化共用尺寸及像素数预检, 诊断入口再校验底层格式, stride 与地址空间; 生产路径由 `Bitmap.getPixels()` 归一化底层存储, 避免旧版 Android 把可读 RGBA_F16 报告为 `NONE` 时被误拒绝. 固定边界样例加 512 组确定性属性输入覆盖零尺寸, 超大像素数, 负值, 过短 stride 与非法格式, 公共入口另覆盖空值和已回收 Bitmap, 均验证为 `IllegalArgumentException`.

随包 `BUILD-SOURCE.md` 现在声明规范化原生源码树及四 ABI 运行时 ELF 指纹. Gradle 只散列会被加载的 ELF 分配段并排除构建 ID, 签名时间戳和调试路径, 从而可跨构建宿主比较实际执行代码与数据. CI 首次验证全部 APK 与声明指纹后清理输出再构建一次, 比对两次生成的清单; 本地完整清理复建所得五项指纹与增量构建完全一致.

验收条件: 四种 ABI 的量化与探测均有自动化覆盖; 金标准与模糊测试纳入常规流水线; 可复现构建校验通过.

## M6: 文档与示例

- [x] (文档) 提供可直接运行的脚本示例: 读取 PNG, 调用量化, 写回文件, 并对比前后体积.
- [x] (文档) 编写面向脚本作者的参数说明 (颜色数, 速度, 质量区间, 抖动) 与取舍建议.
- [x] (文档) 增加安装与故障排查页 (选择 ABI, 升级后重启, 最低宿主版本 5239, 常见错误含义).
- [x] (文档) README 增补 "效果对比" 小节, 用真实样例展示压缩比与视觉差异.

`examples/png-quantization.js` 是可直接复制运行的完整流程: 从脚本目录读取 `input.png`, 使用 `images.quantizeToFile` 流式写出 `output.quantized.png`, 再打印源文件与输出体积, 节省比例, 实际质量, 量化误差及峰值附加工作内存. 示例显式保留默认 16000000 像素和 256 MiB 内存预算, 采用 `minQuality=0` 的尽力而为策略, 避免把可能失败的严格质量门槛误写成通用默认值.

中英文完整指南覆盖四种单架构包与 universal 的选择, 最低宿主版本 5239, 启用与可信加载授权, 升级后重启, `maxColors`, `speed`, 独立质量区间, 抖动, posterize, alpha 与资源预算的取舍, 返回指标, 兼容策略及全部稳定错误码. README 的十种语言均链接示例和指南, 并展示同一组实际处理资产.

效果样例为 1536x1024 真彩色 sRGB PNG, 经插件 x86_64 JNI 路径以 256 色, speed 4 和 1.0 抖动处理后从 2416557 字节降至 724168 字节, 减少 70.03%; 实际质量为 69, 量化误差为 9.832701580618945, 解码像素 SSIM 为 0.860355, PSNR 为 33.5517 dB. x86_64 仪器测试逐字节锁定展示输出; 四 ABI 流水线还统一校验索引 PNG 结构, 至少 65% 的体积下降, 指标范围及解码后平均 RGB 误差. Gradle 文档门禁另行锁定两张图片的尺寸, 色型, 字节数, SHA-256, 示例参数与全部 README 引用.

验收条件: 新用户可仅凭文档完成安装, 调用与调参, 并能自行排查常见问题.

## M7: 插件工具 imagequant_quantize (MCP Server P12 试点, 2026-10-16)

关联 MCP Server 路线图 P12 的决策 D36 / D41 (插件进程内的工具服务, 宿主进程内的加载路径与脚本 API 不变), D51 (JNI 复用宿主类名: `PngQuantBridge` 镜像类从 androidTest 移入主源码并加 keep 规则, `.so`, GPL 对应源码与 `BUILD-SOURCE.md` 指纹均不变) 与 D52 (选项与默认值同 `images.quantize`, 像素与内存上限固定为 1600 万像素 / 256 MiB).

- [x] (插件) `.tool.ImageQuantToolService` (动作 `org.autojs.plugin.TOOL_PROVIDER`, 受 `org.autojs.permission.PLUGIN` 保护, 运行在 `:tool` 进程); PluginInfo 能力声明契约版本 1. 工具目录短名 `imagequant`, 工具 `quantize`: `image` (图片特殊类型), `quality` / `minQuality` / `maxQuality`, `maxColors`, `speed`, `ditheringLevel`, `posterizeBits`, `preserveAlpha`; 风险 `write` (PNG 由宿主写入工作目录), 超时 60 s, 并发 1, 二进制输出 `png` (`image/png`).
- [x] (插件) 先按 IHDR 尺寸检查像素上限再解码; 量化经 `nativeQuantizeToFileDescriptorWithResourceControls` 写入临时文件, 调用方需要输出时以只读描述符交回; 超过 8 MiB 的输入或输出报 `LIMIT_EXCEEDED`, 质量不达标报 `FAILED` (`QUALITY_TOO_LOW`), 取消经 `CancellationToken` 中止.
- [x] (插件) 契约 AAR `libs/plugin-tool-api.aar` 与 `libs/plugin-tool-api.lock.json`, APK 门禁固定其 SHA-256, JVM 测试核对锁文件.
- [x] (验证) JVM `ImageQuantToolCatalogTest` 3 项; G8441 (arm64, Android 9) instrumentation 20/20 (新增 `ImageQuantToolServiceTest` 5 项: 发现, 能力, 目录与 PNG 输出 (16 色调色板), 不要输出时只报体积, 质量下限与像素上限, 取消, 拒绝); 宿主 `ImageQuantPluginToolRoundTripTest` 2 项 (脚本 API 的路径与 ImageWrapper 输入, MCP 会话需要 `files.write`) 与 MCP Server `p12_plugin_tools.py --imagequant` 14/14 在 G8441 (debug) 与小米 23046RP50C (`968e9f18`, Android 15, 1.1.0 release 覆盖 1.0.3) 上均通过.
- [ ] 1.1.0 公开发布前补测 x86_64 模拟器, ColorOS 与 16 KB 设备上的工具服务, 并经 `appendDigestToReleasedFiles` 生成完整发布矩阵.
