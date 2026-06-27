package me.aleksilassila.litematica.excavator.config;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;

/**
 * Controls the excavator's break condition mode.
 */
public enum ExcavateCondition implements IConfigOptionListEntry {
    /** Only break if the block type is completely different (e.g. stone vs dirt). Properties are ignored. */
    BLOCK_TYPE_ONLY("block_type_only", "Block Type Only"),

    /** Break if block type differs, OR if any of the configured properties mismatch. */
    CHECK_PROPERTIES("check_properties", "Check Properties");

    private final String configString;
    private final String displayName;

    ExcavateCondition(String configString, String displayName) {
        this.configString = configString;
        this.displayName = displayName;
    }

    @Override
    public String getStringValue() {
        return configString;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public IConfigOptionListEntry cycle(boolean forward) {
        int id = this.ordinal();
        if (forward) {
            id = (id + 1) % values().length;
        } else {
            id = (id - 1 + values().length) % values().length;
        }
        return values()[id];
    }

    @Override
    public IConfigOptionListEntry fromString(String value) {
        for (ExcavateCondition condition : values()) {
            if (condition.configString.equalsIgnoreCase(value)) {
                return condition;
            }
        }
        return BLOCK_TYPE_ONLY;
    }
}
