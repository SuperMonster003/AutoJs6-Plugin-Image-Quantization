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
