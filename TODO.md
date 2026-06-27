# TODO

## 已完成
- [x] MixinClientPlayerEntity — 核心挖掘 tick 逻辑
- [x] 可配置破坏条件（BLOCK_TYPE_ONLY / CHECK_PROPERTIES）
- [x] 用户自定义属性检测列表（ConfigStringList）
- [x] 多余方块自动破坏（原理图内为空气但实际有方块）
- [x] 原理图范围外方块保护（通过 isWithinSchematicBounds）
- [x] SchematicVerifier 集成（优先使用 Litematica 内置验证器）
- [x] 操作模式联动（EXCAVATE_ONLY / PRINT_ONLY / BOTH）
- [x] 与 ForgematicaPrinter 配置共享（同一 Java 对象引用）
- [x] MixinPrinterOnGameTick — 注入 Printer 使其遵守 operationMode
- [x] MixinPrinterConfigs — 注入专属配置到 Printer 配置列表
- [x] ExcavatorMixinPlugin — Printer 不存在时跳过 Printer 相关 Mixin
- [x] 国际化（en_us + zh_cn）

## 待完成
- [ ] 挖掘时自动切换到正确的工具（提高挖掘速度）
- [ ] 挖掘前检查工具耐久度
- [ ] 支持黑名单/白名单（指定不破坏的方块类型）
- [ ] 声音/粒子效果反馈
- [ ] 更好的 SchematicVerifier 集成（自动触发验证）
- [ ] 性能优化 — 减少每 tick 扫描的方块数
