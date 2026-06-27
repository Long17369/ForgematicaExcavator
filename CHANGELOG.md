# 更新日志

## 0.1.0-mc1.20.1

- 首次发布
- 自动破坏原理图中错误和多余的方块
- 可配置的破坏条件（BLOCK_TYPE_ONLY / CHECK_PROPERTIES）
- 用户自定义属性检测列表（ConfigStringList）
- 与 ForgematicaPrinter 的操作模式联动（EXCAVATE_ONLY / PRINT_ONLY / BOTH）
- 与 ForgematicaPrinter 共享配置键（printingMode、printingInterval、printingRange）
- 与 ForgematicaPrinter 共享热键（CAPS_LOCK 切换、V 按住强制）
- SchematicVerifier 集成，精确检测方块不匹配
- 原理图范围保护（不会破坏原理图外的方块）
- 国际化支持（英文、中文）
- MixinPlugin 条件加载（Printer 不存在时跳过相关 Mixin）
