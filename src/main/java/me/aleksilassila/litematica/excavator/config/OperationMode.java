package me.aleksilassila.litematica.excavator.config;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;

public enum OperationMode implements IConfigOptionListEntry {
    EXCAVATE_ONLY("excavate_only", "Excavate Only"),
    PRINT_ONLY("print_only", "Print Only"),
    BOTH("both", "Both");

    private final String configString;
    private final String displayName;

    OperationMode(String configString, String displayName) {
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
        for (OperationMode mode : values()) {
            if (mode.configString.equalsIgnoreCase(value)) {
                return mode;
            }
        }
        return BOTH;
    }
}
