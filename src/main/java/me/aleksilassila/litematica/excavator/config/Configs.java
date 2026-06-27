package me.aleksilassila.litematica.excavator.config;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigDouble;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.config.options.ConfigStringList;

import java.util.List;

public class Configs {
    // Shared config keys — same names as ForgematicaPrinter so they share values.
    // When Printer is present, these are replaced with references to Printer's actual config objects
    // so that both mods read/write the same config instance.
    public static ConfigInteger PRINTING_INTERVAL = new ConfigInteger("printingInterval", 12, 1, 40, "Printing interval. Lower values mean faster printing speed.\nIf the printer creates \"ghost blocks\" or blocks are facing the wrong way, raise this value.");
    public static ConfigDouble PRINTING_RANGE = new ConfigDouble("printingRange", 5, 2.5, 5, "Printing block place range\nLower values are recommended for servers.");
    public static ConfigBoolean PRINT_MODE = new ConfigBoolean("printingMode", false, "Autobuild / print loaded selection.\nBe aware that some servers and anticheat plugins do not allow printing.");

    // Excavator-specific configs
    public static final ConfigBoolean EXCAVATE_DEBUG = new ConfigBoolean("excavateDebug", false, "Enables Debug logging for excavation.");

    public static final ConfigOptionList EXCAVATE_CONDITION = new ConfigOptionList("excavateCondition", ExcavateCondition.BLOCK_TYPE_ONLY,
            "Controls when the excavator should break a block.\n" +
            "BLOCK_TYPE_ONLY: Only break if the block type is completely different (e.g. stone vs dirt).\n" +
            "CHECK_PROPERTIES: Also break if any of the configured properties mismatch.");

    public static final ConfigStringList EXCAVATE_PROPERTIES = new ConfigStringList("excavateProperties",
            ImmutableList.of("facing", "axis", "rotation", "half", "waterlogged"),
            "List of block state property names to check when EXCAVATE_CONDITION is CHECK_PROPERTIES.\n" +
            "Common properties: facing, axis, rotation, half, waterlogged, open, powered, lit, shape, type, mode, part, attached, extended, inverted, etc.\n" +
            "Leave empty to check ALL properties.");

    // operationMode — only shown when ForgematicaPrinter is also installed
    public static final ConfigOptionList OPERATION_MODE = new ConfigOptionList("operationMode", OperationMode.BOTH,
            "Operation mode when both Printer and Excavator are installed.\n" +
            "EXCAVATE_ONLY: Only excavate incorrect blocks.\n" +
            "PRINT_ONLY: Only print missing blocks.\n" +
            "BOTH: Both excavate and print.");

    private static boolean printerPresent = false;

    public static void detectPrinter() {
        printerPresent = net.minecraftforge.fml.ModList.get().isLoaded("forgematica_printer");

        if (printerPresent) {
            // Replace shared config references with Printer's actual config objects
            // so both mods read/write the SAME config instance.
            // Otherwise Excavator's PRINT_MODE would always be false because malilib
            // only updates the config object that was registered in the config list
            // (which is Printer's when both mods are installed).
            PRINT_MODE = me.aleksilassila.litematica.printer.config.Configs.PRINT_MODE;
            PRINTING_INTERVAL = me.aleksilassila.litematica.printer.config.Configs.PRINTING_INTERVAL;
            PRINTING_RANGE = me.aleksilassila.litematica.printer.config.Configs.PRINTING_RANGE;
        }
    }

    public static boolean isPrinterPresent() {
        return printerPresent;
    }

    public static ImmutableList<IConfigBase> getConfigList() {
        List<IConfigBase> list = new java.util.ArrayList<>(fi.dy.masa.litematica.config.Configs.Generic.OPTIONS);
        list.add(PRINT_MODE);
        list.add(PRINTING_INTERVAL);
        list.add(PRINTING_RANGE);
        list.add(EXCAVATE_CONDITION);
        list.add(EXCAVATE_PROPERTIES);
        list.add(EXCAVATE_DEBUG);

        // Only add operationMode when Printer is also present
        if (printerPresent) {
            list.add(OPERATION_MODE);
        }

        return ImmutableList.copyOf(list);
    }
}
