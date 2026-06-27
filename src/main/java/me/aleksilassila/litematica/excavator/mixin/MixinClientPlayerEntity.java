package me.aleksilassila.litematica.excavator.mixin;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import me.aleksilassila.litematica.excavator.ExcavatorReference;
import me.aleksilassila.litematica.excavator.config.Configs;
import me.aleksilassila.litematica.excavator.config.ExcavateCondition;
import me.aleksilassila.litematica.excavator.config.Hotkeys;
import me.aleksilassila.litematica.excavator.config.OperationMode;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Mixin into MinecraftClient.tick() instead of ClientPlayerEntity.tick()
 * to avoid conflict with ForgematicaPrinter's MixinClientPlayerEntity
 * which uses extends AbstractClientPlayerEntity syntax.
 */
@Mixin(MinecraftClient.class)
public class MixinClientPlayerEntity {
    @Unique
    private static final Logger LOGGER = LogManager.getLogger(ExcavatorReference.MOD_ID);

    @Unique
    private int excavateTick = 0;

    @Inject(at = @At("TAIL"), method = "tick")
    public void onTick(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        if (client.world == null || player == null) {
            return;
        }

        // Check if excavation should be active
        if (!shouldExcavate()) {
            return;
        }

        // Check if player can modify world
        if (!player.getAbilities().allowModifyWorld) {
            return;
        }

        // Rate limit: respect PRINTING_INTERVAL at the mixin level
        int tickRate = Configs.PRINTING_INTERVAL.getIntegerValue();
        excavateTick++;
        if (excavateTick % tickRate != 0) {
            return;
        }

        // Run excavator multiple times per tick for faster excavation (like Printer does)
        for (int i = 0; i < 10; i++) {
            if (!tryExcavate(player)) {
                break;
            }
        }
    }

    @Unique
    private boolean shouldExcavate() {
        boolean printerPresent = Configs.isPrinterPresent();

        if (printerPresent) {
            // When Printer is present, respect operationMode
            OperationMode mode = (OperationMode) Configs.OPERATION_MODE.getOptionListValue();
            if (mode == OperationMode.PRINT_ONLY) {
                return false;
            }
            // EXCAVATE_ONLY or BOTH — proceed
        }

        // Check printingMode toggle or force key
        return Configs.PRINT_MODE.getBooleanValue() || Hotkeys.PRINT.getKeybind().isPressed();
    }

    /**
     * Try to excavate one incorrect block. Returns true if a block was broken,
     * false if no more blocks need breaking.
     * Prefers Litematica's SchematicVerifier if available, otherwise falls back
     * to manual BlockState comparison with schematic bounds checking.
     */
    @Unique
    private boolean tryExcavate(ClientPlayerEntity player) {
        WorldSchematic worldSchematic = SchematicWorldHandler.getSchematicWorld();
        if (worldSchematic == null) {
            return false;
        }

        ClientWorld clientWorld = player.clientWorld;
        if (clientWorld == null) {
            return false;
        }

        // Try to use Litematica's own verifier (more accurate, handles bounds correctly)
        SchematicVerifier verifier = getActiveVerifier();

        List<BlockPos> positions = getReachablePositions(player);
        for (BlockPos pos : positions) {
            // Skip positions that were recently placed by Printer (avoid ping-pong)
            if (Configs.isPrinterPresent() && WorldUtils.easyPlaceIsPositionCached(pos)) {
                continue;
            }

            BlockState currentState = clientWorld.getBlockState(pos);

            // Skip if current block is air — nothing to break
            if (currentState.isAir()) {
                continue;
            }

            // Skip unbreakable blocks (bedrock, barrier, etc.)
            if (currentState.getHardness(clientWorld, pos) < 0) {
                continue;
            }

            if (verifier != null) {
                // Use verifier for accurate mismatch detection
                SchematicVerifier.BlockMismatch mismatch = verifier.getMismatchForPosition(pos);
                if (mismatch == null) continue;

                SchematicVerifier.MismatchType type = mismatch.mismatchType;
                if (type == SchematicVerifier.MismatchType.EXTRA || type == SchematicVerifier.MismatchType.WRONG_BLOCK) {
                    breakBlock(pos, currentState, mismatch.stateExpected);
                    return true;
                }
                if (type == SchematicVerifier.MismatchType.WRONG_STATE) {
                    if (shouldBreakBlock(currentState, mismatch.stateExpected)) {
                        breakBlock(pos, currentState, mismatch.stateExpected);
                        return true;
                    }
                }
            } else {
                // Fallback: manual BlockState comparison
                BlockState targetState = worldSchematic.getBlockState(pos);

                if (currentState.equals(targetState)) continue;

                // Schematic says air → extra block. Only break if within schematic bounds.
                if (targetState.isAir()) {
                    if (isWithinSchematicBounds(worldSchematic, pos)) {
                        breakBlock(pos, currentState, targetState);
                        return true;
                    }
                    continue;
                }

                // Different block → check condition
                if (shouldBreakBlock(currentState, targetState)) {
                    breakBlock(pos, currentState, targetState);
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks if a position is within the schematic's bounds.
     */
    @Unique
    private static boolean isWithinSchematicBounds(WorldSchematic worldSchematic, BlockPos pos) {
        return worldSchematic.getChunkManager().getChunkIfExists(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    /**
     * Gets the currently active SchematicVerifier, if any.
     */
    @Unique
    @Nullable
    private static SchematicVerifier getActiveVerifier() {
        List<SchematicVerifier> verifiers = SchematicVerifierAccessor.getActiveVerifiers();
        if (!verifiers.isEmpty()) {
            SchematicVerifier v = verifiers.get(0);
            if (v.isFinished()) {
                return v;
            }
        }
        return null;
    }

    @Unique
    private void breakBlock(BlockPos pos, BlockState currentState, BlockState targetState) {
        if (Configs.EXCAVATE_DEBUG.getBooleanValue()) {
            LOGGER.info("[Excavator] Breaking incorrect block at {} (current: {}, target: {})",
                    pos, currentState.getBlock().getName(),
                    targetState.isAir() ? "AIR" : targetState.getBlock().getName());
        }
        MinecraftClient.getInstance().interactionManager.attackBlock(pos, net.minecraft.util.math.Direction.UP);
    }

    @Unique
    private List<BlockPos> getReachablePositions(ClientPlayerEntity player) {
        int maxReach = (int) Math.ceil(Configs.PRINTING_RANGE.getDoubleValue());
        double maxReachSquared = MathHelper.square(Configs.PRINTING_RANGE.getDoubleValue());

        ArrayList<BlockPos> positions = new ArrayList<>();

        for (int y = -maxReach; y < maxReach + 1; y++) {
            for (int x = -maxReach; x < maxReach + 1; x++) {
                for (int z = -maxReach; z < maxReach + 1; z++) {
                    BlockPos blockPos = player.getBlockPos().add(x, y, z);

                    if (!DataManager.getRenderLayerRange().isPositionWithinRange(blockPos)) {
                        continue;
                    }
                    if (player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos)) > maxReachSquared) {
                        continue;
                    }

                    positions.add(blockPos);
                }
            }
        }

        return positions;
    }

    /**
     * Determines if a block should be broken based on the current ExcavateCondition setting
     * and the user-configured property list.
     */
    @Unique
    private static boolean shouldBreakBlock(BlockState currentState, BlockState targetState) {
        // Different block type → always break
        if (currentState.getBlock() != targetState.getBlock()) {
            return true;
        }

        // Same block type — check condition
        ExcavateCondition condition = (ExcavateCondition) Configs.EXCAVATE_CONDITION.getOptionListValue();
        if (condition == ExcavateCondition.BLOCK_TYPE_ONLY) {
            return false;
        }

        // CHECK_PROPERTIES mode — check user-configured property list
        return hasConfiguredPropertyMismatch(currentState, targetState);
    }

    /**
     * Checks if two block states of the same block type have mismatched properties,
     * based on the user-configured property name list.
     * If the property list is empty, checks ALL properties.
     */
    @Unique
    private static boolean hasConfiguredPropertyMismatch(BlockState current, BlockState target) {
        List<String> properties = Configs.EXCAVATE_PROPERTIES.getStrings();

        // Empty list → check all properties
        if (properties.isEmpty()) {
            return !current.equals(target);
        }

        for (String name : properties) {
            if (name.isEmpty()) continue;
            Property<?> property = current.getBlock().getStateManager().getProperty(name);
            if (property != null) {
                if (!current.get(property).equals(target.get(property))) {
                    return true;
                }
            }
        }
        return false;
    }
}
