package me.aleksilassila.litematica.excavator.mixin;

import fi.dy.masa.malilib.config.IConfigBase;
import me.aleksilassila.litematica.excavator.config.Configs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * When ForgematicaPrinter is present, Printer's own mixins handle injecting
 * the shared configs/hotkeys into Litematica. This mixin appends Excavator's
 * UNIQUE configs (excavateCondition, excavateProperties, excavateDebug,
 * operationMode) to Printer's config list so they appear in the GUI and
 * are saved/loaded.
 */
@Mixin(value = me.aleksilassila.litematica.printer.config.Configs.class, remap = false)
public class MixinPrinterConfigs {

    @ModifyArg(method = "getConfigList",
               at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableList;copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;"),
               index = 0)
    private static java.util.Collection<IConfigBase> appendExcavatorConfigs(java.util.Collection<IConfigBase> original) {
        // Append Excavator's unique configs that Printer doesn't have
        java.util.ArrayList<IConfigBase> list = new java.util.ArrayList<>(original);
        list.add(Configs.EXCAVATE_CONDITION);
        list.add(Configs.EXCAVATE_PROPERTIES);
        list.add(Configs.EXCAVATE_DEBUG);
        list.add(Configs.OPERATION_MODE);
        return list;
    }
}
