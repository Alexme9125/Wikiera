package com.wikiera.core.text;

import java.util.List;

/** Measured input or output column of a machine card. Slot rows precede the fluid labels. */
public record MachineRecipeLayout(
        int width, int columns, int itemHeight, List<String> fluids, int height) {
    /** Each slot is 18 pixels wide, with two pixels between neighboring slots. */
    public static final int PITCH = 20;
    /** Space for a droplet and its margin. */
    public static final int LABEL_INSET = 18;

    /** Measure with the active font so rendered content and the scrollable card agree. */
    public static MachineRecipeLayout measure(
            TextMetrics font, int width, int items, boolean largeOutput, String fluid) {
        int columns = Math.max(1, width / PITCH);
        int itemHeight = largeOutput && items == 1 ? 26 : (items + columns - 1) / columns * PITCH;
        List<String> lines = fluid.isBlank()
                ? List.of()
                : font.wrapText(fluid.replace(" + ", "\n"), Math.max(1, width - LABEL_INSET));
        int fluidHeight = lines.isEmpty() ? 0 : Math.max(16, lines.size() * (font.lineHeight() + 2));
        int gap = itemHeight > 0 && fluidHeight > 0 ? 3 : 0;
        return new MachineRecipeLayout(width, columns, itemHeight, List.copyOf(lines),
                itemHeight + gap + fluidHeight);
    }
}
