package me.aleksilassila.litematica.excavator.mixin;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import me.aleksilassila.litematica.excavator.config.Hotkeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Injects Excavator configs/hotkeys into Litematica's load/save cycle.
 * When ForgematicaPrinter is also present, these redirects will be skipped
 * (Printer's own mixins take precedence). In that case, the PrinterConfigsMixin
 * handles injecting Excavator's unique configs into Printer's config list.
 */
@Mixin(value = Configs.class, remap = false)
public class MixinConfigsMixin {
    @Redirect(method = "loadFromFile", at = @At(value = "FIELD", target = "Lfi/dy/masa/litematica/config/Configs$Generic;OPTIONS:Lcom/google/common/collect/ImmutableList;"), require = 0)
    private static ImmutableList<IConfigBase> moreOptions() {
        return me.aleksilassila.litematica.excavator.config.Configs.getConfigList();
    }

    @Redirect(method = "saveToFile", at = @At(value = "FIELD", target = "Lfi/dy/masa/litematica/config/Configs$Generic;OPTIONS:Lcom/google/common/collect/ImmutableList;"), require = 0)
    private static ImmutableList<IConfigBase> moreeOptions() {
        return me.aleksilassila.litematica.excavator.config.Configs.getConfigList();
    }

    @Redirect(method = "loadFromFile", at = @At(value = "FIELD", target = "Lfi/dy/masa/litematica/config/Hotkeys;HOTKEY_LIST:Ljava/util/List;"), require = 0)
    private static List<ConfigHotkey> moreHotkeys() {
        return Hotkeys.getHotkeyList();
    }

    @Redirect(method = "saveToFile", at = @At(value = "FIELD", target = "Lfi/dy/masa/litematica/config/Hotkeys;HOTKEY_LIST:Ljava/util/List;"), require = 0)
    private static List<ConfigHotkey> moreeHotkeys() {
        return Hotkeys.getHotkeyList();
    }
}
