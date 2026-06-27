package me.aleksilassila.litematica.excavator.config;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindSettings;

import java.util.List;

public class Hotkeys {
    // Shared hotkeys — same names as ForgematicaPrinter so they share keybinds.
    // When Printer is present, these are replaced with references to Printer's actual hotkey objects
    // so that both mods read/write the SAME hotkey instance.
    public static ConfigHotkey PRINT = new ConfigHotkey("print", "V", KeybindSettings.PRESS_ALLOWEXTRA_EMPTY, "Prints while pressed");
    public static ConfigHotkey TOGGLE_PRINTING_MODE = new ConfigHotkey("togglePrintingMode", "CAPS_LOCK", KeybindSettings.PRESS_ALLOWEXTRA_EMPTY, "Allows quickly toggling on/off Printing mode");

    public static void syncWithPrinter() {
        PRINT = me.aleksilassila.litematica.printer.config.Hotkeys.PRINT;
        TOGGLE_PRINTING_MODE = me.aleksilassila.litematica.printer.config.Hotkeys.TOGGLE_PRINTING_MODE;
    }

    public static List<ConfigHotkey> getHotkeyList() {
        List<ConfigHotkey> list = new java.util.ArrayList<>(fi.dy.masa.litematica.config.Hotkeys.HOTKEY_LIST);
        list.add(PRINT);
        list.add(TOGGLE_PRINTING_MODE);

        return ImmutableList.copyOf(list);
    }
}
