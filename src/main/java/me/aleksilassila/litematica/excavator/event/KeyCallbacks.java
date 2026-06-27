package me.aleksilassila.litematica.excavator.event;

import fi.dy.masa.malilib.hotkeys.KeyCallbackToggleBooleanConfigWithMessage;
import me.aleksilassila.litematica.excavator.config.Configs;
import me.aleksilassila.litematica.excavator.config.Hotkeys;
import net.minecraft.client.MinecraftClient;

public class KeyCallbacks {
    public static void init(MinecraftClient mc) {
        Hotkeys.TOGGLE_PRINTING_MODE.getKeybind().setCallback(
                new KeyCallbackToggleBooleanConfigWithMessage(Configs.PRINT_MODE));
    }
}
