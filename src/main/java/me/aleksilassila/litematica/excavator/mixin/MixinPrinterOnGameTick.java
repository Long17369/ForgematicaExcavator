package me.aleksilassila.litematica.excavator.mixin;

import me.aleksilassila.litematica.excavator.config.Configs;
import me.aleksilassila.litematica.excavator.config.OperationMode;
import me.aleksilassila.litematica.printer.Printer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Injects operationMode check into Printer.onGameTick().
 * When operationMode is EXCAVATE_ONLY, Printer should not place blocks.
 * When operationMode is PRINT_ONLY, Printer works normally (Excavator skips via its own logic).
 * When operationMode is BOTH, both work normally.
 */
@Mixin(value = Printer.class, remap = false)
public class MixinPrinterOnGameTick {

    @Inject(method = "onGameTick", at = @At("HEAD"), cancellable = true)
    public void checkOperationMode(CallbackInfoReturnable<Boolean> cir) {
        if (Configs.isPrinterPresent()) {
            OperationMode mode = (OperationMode) Configs.OPERATION_MODE.getOptionListValue();
            if (mode == OperationMode.EXCAVATE_ONLY) {
                cir.setReturnValue(false);
            }
        }
    }
}
