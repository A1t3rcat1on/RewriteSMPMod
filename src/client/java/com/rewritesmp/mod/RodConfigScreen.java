package com.rewritesmp.mod;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RodConfigScreen extends Screen {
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
        super(Text.literal("Rewrite SMP - Rod Settings"));
        mobOneIndex = indexOf(RodConfig.mobOne);
        mobTwoIndex = indexOf(RodConfig.mobTwo);
        mobThreeIndex = indexOf(RodConfig.mobThree);
    }

    private int indexOf(String id) {
        for (int i = 0; i < MOBS.length; i++) {
            if (mobId(i).equals(id)) return i;
        }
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
        int center = this.width / 2;
        int top = this.height / 2 - 90;
        addDrawableChild(ButtonWidget.builder(distanceText(), b -> {
            portalDistance = portalDistance >= 128 ? 1 : portalDistance + 1;
            b.setMessage(distanceText());
        }).dimensions(center - 150, top, 300, 20).build());

        addDrawableChild(ButtonWidget.builder(mobText(1, mobOneIndex), b -> {
            mobOneIndex = (mobOneIndex + 1) % 8;
            b.setMessage(mobText(1, mobOneIndex));
        }).dimensions(center - 150, top + 28, 300, 20).build());

        addDrawableChild(ButtonWidget.builder(mobText(2, mobTwoIndex), b -> {
            mobTwoIndex = (mobTwoIndex + 1) % 9;
            b.setMessage(mobText(2, mobTwoIndex));
        }).dimensions(center - 150, top + 52, 300, 20).build());

        addDrawableChild(ButtonWidget.builder(mobText(3, mobThreeIndex), b -> {
            mobThreeIndex = (mobThreeIndex + 1) % 9;
            b.setMessage(mobText(3, mobThreeIndex));
        }).dimensions(center - 150, top + 76, 300, 20).build());

        addDrawableChild(ButtonWidget.builder(totalText(), b -> {
            mobTotal = mobTotal >= 30 ? 1 : mobTotal + 1;
            b.setMessage(totalText());
        }).dimensions(center - 150, top + 104, 300, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            RodConfig.setPortalDistance(portalDistance);
            RodConfig.setMobTotal(mobTotal);
            RodConfig.mobOne = mobId(mobOneIndex);
            RodConfig.mobTwo = mobId(mobTwoIndex);
            RodConfig.mobThree = mobId(mobThreeIndex);
            close();
        }).dimensions(center - 75, top + 136, 150, 20).build());
    }

    private Text distanceText() {
        return Text.literal("Portal distance: " + portalDistance + " blocks");
    }

    private Text totalText() {
        return Text.literal("Total mobs: " + mobTotal);
    }

    private Text mobText(int slot, int index) {
        return Text.literal("Mob " + slot + ": " + MOBS[index]);
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 112, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
