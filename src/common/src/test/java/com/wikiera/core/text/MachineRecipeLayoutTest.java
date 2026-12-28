package com.wikiera.core.text;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MachineRecipeLayoutTest {
    private final TextMetrics font = new TextMetrics() {
        public int fontWidth(String text) { return text.length() * 6; }
        public int lineHeight() { return 9; }
        public String plainSubstrByWidth(String text, int width) {
            return text.substring(0, Math.min(text.length(), width / 6));
        }
    };

    @Test
    void allSlotsAndThreeFluidStreamsFitIncludingNarrowWindows() {
        String input = "500 mB sulfuric acid + 100 mB water + 200 mB sodium hydroxide";
        for (int width : new int[]{48, 72, 114, 119}) {
            for (int slots = 0; slots <= 9; slots++) {
                var layout = MachineRecipeLayout.measure(font, width, slots, false, input);
                assertTrue(layout.columns() * MachineRecipeLayout.PITCH <= width);
                assertTrue(layout.itemHeight() / MachineRecipeLayout.PITCH * layout.columns() >= slots);
                assertEquals(input.replace(" + ", "").replace(" ", ""),
                        String.join("", layout.fluids()).replace(" ", ""));
                for (String line : layout.fluids()) {
                    assertTrue(font.fontWidth(line) + MachineRecipeLayout.LABEL_INSET <= width);
                }
                assertTrue(layout.height() >= layout.itemHeight() + 11 * layout.fluids().size());
            }
        }
    }

    @Test
    void singleOutputAndEmptyStreamsUseOnlyTheSpaceTheyNeed() {
        assertEquals(0, MachineRecipeLayout.measure(font, 72, 0, false, "").height());
        assertEquals(26, MachineRecipeLayout.measure(font, 72, 1, true, "").height());
        assertEquals(45, MachineRecipeLayout.measure(font, 114, 1, true, "100 mB 水").height());
        assertEquals(16, MachineRecipeLayout.measure(font, 114, 0, false, "100 mB 水").height());
    }
}
