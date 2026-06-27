package org.thinkingstudio.forgematica.excavator;

import me.aleksilassila.litematica.excavator.ExcavatorReference;
import me.aleksilassila.litematica.excavator.config.Configs;
import me.aleksilassila.litematica.excavator.config.Hotkeys;
import me.aleksilassila.litematica.excavator.event.KeyCallbacks;
import net.minecraft.client.MinecraftClient;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.thinkingstudio.mafglib.util.ForgeUtils;

@Mod(value = ExcavatorReference.MOD_ID)
public class ForgematicaExcavator {
    private static final Logger LOGGER = LogManager.getLogger(ExcavatorReference.MOD_ID);

    public ForgematicaExcavator() {
        if (FMLLoader.getDist().isClient()) {
            var modContainer = ModLoadingContext.get().getActiveContainer();
            ForgeUtils.getInstance().getClientModIgnoredServerOnly(modContainer);

            // Detect if ForgematicaPrinter is installed and sync config/hotkey references
            Configs.detectPrinter();
            if (Configs.isPrinterPresent()) {
                Hotkeys.syncWithPrinter();
            }

            // Initialize key callbacks
            KeyCallbacks.init(MinecraftClient.getInstance());

            LOGGER.info("{} initialized. Printer present: {}", ExcavatorReference.MOD_STRING, Configs.isPrinterPresent());
        }
    }
}
