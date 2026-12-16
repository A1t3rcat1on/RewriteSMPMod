package com.rewritesmp.mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RodConfigScreen extends Screen {
    private enum Category { RODS, GENERAL, EFFECTS, ABOUT }
    private Category selected = Category.RODS;

    private int portalDistance = RodConfig.portalDistance;
    private int mobTotal = RodConfig.mobTotal;
    private int mobOneIndex;
    private int mobTwoIndex = 3;
    private int mobThreeIndex = 8;

    private static final String[] MOBS = {
            "Warden", "Wither", "Zombie", "Skeleton", "Husk",
            "Charged Creeper", "Wither Skeleton", "Spider", "None"
    };

    public RodConfigScreen() {
        super(Component.literal("Rewrite SMP Settings"));
        mobOneIndex = indexOf(RodConfig.mobOne);
        mobTwoIndex = indexOf(RodConfig.mobTwo);
        mobThreeIndex = indexOf(RodConfig.mobThree);
    }

    private int indexOf(String id) {
        for (int i = 0; i < MOBS.length; i++) if (mobId(i).equals(id)) return i;
        return 8;
    }

    private String mobId(int index) {
        return switch (index) {
            case 0 -> "minecraft:warden";
            case 1 -> "minecraft:wither";
            case 2 -> "minecraft:zombie";
            case 3 -> "minecraft:skeleton";
            case 4 -> "minecraft:husk";
            case 5 -> "minecraft:creeper";
            case 6 -> "minecraft:wither_skeleton";
            case 7 -> "minecraft:spider";
            default -> "none";
        };
    }

    @Override
    protected void init() {
        clearWidgets();
        int sideWidth = 112;
        int centerX = sideWidth + (width - sideWidth) / 2;
        int top = height / 2 - 88;

        addRenderableWidget(Button.builder(Component.literal("Rods"), b -> {
            selected = Category.RODS;
            rebuildWidgets();
        }).bounds(8, 35, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("General"), b -> {
            selected = Category.GENERAL;
            rebuildWidgets();
        }).bounds(8, 59, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Effects"), b -> {
            selected = Category.EFFECTS;
            rebuildWidgets();
        }).bounds(8, 83, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("About"), b -> {
            selected = Category.ABOUT;
            rebuildWidgets();
        }).bounds(8, 107, 96, 20).build());

        if (selected == Category.RODS) {
            addRenderableWidget(Button.builder(distanceText(), b -> {
                portalDistance = portalDistance >= 128 ? 1 : portalDistance + 1;
                b.setMessage(distanceText());
            }).bounds(centerX - 145, top, 290, 20).build());

            addRenderableWidget(Button.builder(mobText(1, mobOneIndex), b -> {
                mobOneIndex = (mobOneIndex + 1) % 8;
                b.setMessage(mobText(1, mobOneIndex));
            }).bounds(centerX - 145, top + 28, 290, 20).build());

            addRenderableWidget(Button.builder(mobText(2, mobTwoIndex), b -> {
                mobTwoIndex = (mobTwoIndex + 1) % 9;
                b.setMessage(mobText(2, mobTwoIndex));
            }).bounds(centerX - 145, top + 52, 290, 20).build());

            addRenderableWidget(Button.builder(mobText(3, mobThreeIndex), b -> {
                mobThreeIndex = (mobThreeIndex + 1) % 9;
                b.setMessage(mobText(3, mobThreeIndex));
            }).bounds(centerX - 145, top + 76, 290, 20).build());

            addRenderableWidget(Button.builder(totalText(), b -> {
                mobTotal = mobTotal >= 30 ? 1 : mobTotal + 1;
                b.setMessage(totalText());
            }).bounds(centerX - 145, top + 104, 290, 20).build());

            addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
                RodConfig.setPortalDistance(portalDistance);
                RodConfig.setMobTotal(mobTotal);
                RodConfig.mobOne = mobId(mobOneIndex);
                RodConfig.mobTwo = mobId(mobTwoIndex);
                RodConfig.mobThree = mobId(mobThreeIndex);
                onClose();
            }).bounds(centerX - 65, top + 136, 130, 20).build());
        }
    }

    private Component distanceText() {
        return Component.literal("Portal distance: " + portalDistance + " blocks");
    }

    private Component totalText() {
        return Component.literal("Total mobs: " + mobTotal);
    }

    private Component mobText(int slot, int index) {
        return Component.literal("Mob " + slot + ": " + MOBS[index]);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
        graphics.fill(0, 0, 112, height, 0xAA202020);
        graphics.drawString(font, Component.literal("CATEGORIES"), 10, 17, 0xAAAAAA);
        if (selected != Category.RODS) {
            graphics.drawCenteredString(font, Component.literal("There are nothing in here."),
                    112 + (width - 112) / 2, height / 2, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
