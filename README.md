# Forgematica Excavator

Automatically breaks incorrectly placed blocks in Litematica schematics.

Designed to work alongside [ForgematicaPrinter](https://github.com/Long17369/ForgematicaPrinter)
for full build automation — Printer places blocks, Excavator removes mistakes.

## Features

- **Auto-break wrong blocks** — breaks blocks that don't match the loaded schematic
- **Auto-break extra blocks** — removes blocks that shouldn't be there (schematic says air)
- **Configurable break conditions** — choose to only break wrong block types, or also check
  specific properties like facing, axis, rotation, etc.
- **Operation mode coordination** — when ForgematicaPrinter is installed, you can choose
  `EXCAVATE_ONLY` / `PRINT_ONLY` / `BOTH` to control both mods together
- **Shared configuration** — shares the same config keys as ForgematicaPrinter
  (`printingMode`, `printingInterval`, `printingRange`) so both mods stay in sync
- **Same hotkeys** — `CAPS_LOCK` to toggle, `V` to force while held

## Configuration

| Config | Type | Default | Description |
|--------|------|---------|-------------|
| `printingMode` | Boolean | `false` | Master toggle for printing/excavating |
| `printingInterval` | Integer | `12` | Ticks between actions (lower = faster) |
| `printingRange` | Double | `5` | Max reach distance in blocks |
| `excavateCondition` | OptionList | `BLOCK_TYPE_ONLY` | `BLOCK_TYPE_ONLY` or `CHECK_PROPERTIES` |
| `excavateProperties` | StringList | `facing, axis, rotation, half, waterlogged` | Properties to check in `CHECK_PROPERTIES` mode. Empty = all |
| `excavateDebug` | Boolean | `false` | Enable debug logging |
| `operationMode` | OptionList | `BOTH` | Only shown when Printer is installed. `EXCAVATE_ONLY` / `PRINT_ONLY` / `BOTH` |

## How It Works

1. Load a Litematica schematic
2. Enable `printingMode` (or hold `V`)
3. Excavator scans reachable positions each tick
4. If a block doesn't match the schematic (wrong type, extra block, or wrong properties
   depending on settings), it gets broken
5. When Printer is also installed, `operationMode` controls which mod is active

## Dependencies

- Minecraft 1.20.1
- Forge 47.3+
- [Mafglib](https://modrinth.com/mod/mafglib)
- [Forgematica](https://modrinth.com/mod/forgematica)
- [ForgematicaPrinter](https://github.com/Long17369/ForgematicaPrinter) (optional, for coordinated mode)

## License

AGPLv3
