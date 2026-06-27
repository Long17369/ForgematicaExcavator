# Forgematica Excavator（挖掘机）

自动破坏 Litematica 原理图中放置错误的方块。

与 [ForgematicaPrinter](https://github.com/Long17369/ForgematicaPrinter) 配合使用，
实现全自动建造——打印机放置方块，挖掘机清除错误。

## 功能

- **自动破坏错误方块** — 破坏与原理图不匹配的方块
- **自动破坏多余方块** — 清除原理图中不该存在的方块（原理图显示为空气的位置）
- **可配置的破坏条件** — 可选择仅破坏类型不同的方块，或同时检查特定属性（如朝向、轴向等）
- **操作模式联动** — 当安装了 ForgematicaPrinter 时，可通过 `operationMode` 选择
  `EXCAVATE_ONLY`（仅挖掘）/ `PRINT_ONLY`（仅打印）/ `BOTH`（同时进行）
- **共享配置** — 与 ForgematicaPrinter 共享相同的配置键
  （`printingMode`、`printingInterval`、`printingRange`），两个 mod 保持同步
- **共享热键** — `CAPS_LOCK` 切换开关，`V` 按住强制执行

## 配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `printingMode` | 布尔 | `false` | 打印/挖掘总开关 |
| `printingInterval` | 整数 | `12` | 操作间隔（tick），越低越快 |
| `printingRange` | 浮点 | `5` | 最大操作距离（方块） |
| `excavateCondition` | 选项列表 | `BLOCK_TYPE_ONLY` | `BLOCK_TYPE_ONLY` 或 `CHECK_PROPERTIES` |
| `excavateProperties` | 字符串列表 | `facing, axis, rotation, half, waterlogged` | `CHECK_PROPERTIES` 模式下检查的属性。留空 = 全部 |
| `excavateDebug` | 布尔 | `false` | 启用调试日志 |
| `operationMode` | 选项列表 | `BOTH` | 仅当 Printer 安装时显示。`EXCAVATE_ONLY` / `PRINT_ONLY` / `BOTH` |

## 工作原理

1. 加载 Litematica 原理图
2. 开启 `printingMode`（或按住 `V`）
3. 挖掘机每 tick 扫描可达范围内的方块
4. 如果方块与原理图不匹配（类型错误、多余方块、或属性不匹配），则将其破坏
5. 当 Printer 也安装时，`operationMode` 控制哪个 mod 处于活动状态

## 依赖

- Minecraft 1.20.1
- Forge 47.3+
- [Mafglib](https://modrinth.com/mod/mafglib)
- [Forgematica](https://modrinth.com/mod/forgematica)
- [ForgematicaPrinter](https://github.com/Long17369/ForgematicaPrinter)（可选，用于联动模式）

## 许可

AGPLv3
