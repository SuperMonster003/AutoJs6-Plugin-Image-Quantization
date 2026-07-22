## 版本历史

# v1.0.0

###### 2026/07/23

* `功能` 发布适用于 AutoJs6 的独立 libimagequant 2.17.0 和 libpng 1.6.49 原生运行时插件, 支持契约版本 1 发现机制
* `功能` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK, 每个 APK 仅包含使用 c++_static 构建的自包含 libpngquant_bridge.so
* `功能` 打包本地化元数据及完整 GPLv3, 上游许可证, 对应源码提供说明和可复现构建材料
* `修复` 强化 JNI 桥接层, 支持含 stride 的输入行, 检查原生返回值和尺寸, 将 libpng longjmp 限制在纯 C 边界并转换 Java 异常
* `改进` 增加 JVM 和 APK 门禁, 校验契约元数据, ABI 库存, ELF 架构, NDK 来源, JNI 导出, 静态依赖和许可证资产
