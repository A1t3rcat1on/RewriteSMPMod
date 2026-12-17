package com.rewritesmp.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RodConfigScreen extends Screen {
    private enum Category { HOME, ITEMS, RODS, TEAMS }
    private enum Rod { WIND_CHARGE, MOB_SPAWNER, PORTAL_LINK }

    private Category selected = Category.HOME;
    private Rod selectedRod = Rod.WIND_CHARGE;
    private boolean customizing;

    private int portalDistance = RodConfig.portalDistance;
    private int mobTotal = RodConfig.mobTotal;
    private int mobOneIndex;
    private int mobTwoIndex;
    private int mobThreeIndex;

    private static final String[] MOBS = {
            "Warden", "Wither", "Zombie", "Skeleton", "Husk",
            "Charged Creeper", "Wither Skeleton", "Spider", "None"
    };

    public RodConfigScreen() {
        super(Component.literal("Rewrite SMP"));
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

    private int panelLeft() { return Math.max(12, (width - Math.min(780, width - 24)) / 2); }
    private int panelWidth() { return Math.min(780, width - 24); }
    private int panelTop() { return Math.max(12, (height - Math.min(570, height - 24)) / 2); }
    private int panelHeight() { return Math.min(570, height - 24); }
    private int sideWidth() { return Math.min(154, panelWidth() / 3); }
    private int contentLeft() { return panelLeft() + sideWidth() + 12; }
    private int contentWidth() { return panelWidth() - sideWidth() - 24; }

    @Override
    protected void init() {
        clearWidgets();
        int left = panelLeft();
        int top = panelTop();
        int side = sideWidth();
        int contentX = contentLeft();
        int contentW = contentWidth();

        String[] labels = {"Home", "Items", "Rods", "Teams"};
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            final Category category = categories[i];
            int y = top + 54 + i * 34;
            addRenderableWidget(Button.builder(Component.literal((selected == category ? "▸ " : "") + labels[i]), b -> {
                selected = category;
                customizing = false;
                rebuildWidgets();
            }).bounds(left + 10, y, side - 20, 26).build());
        }

        if (selected != Category.RODS) return;

        if (!customizing) {
            int cardY = top + panelHeight() - 92;
            int gap = 8;
            int cardW = (contentW - gap * 2) / 3;
            addRenderableWidget(rodCard(Rod.WIND_CHARGE, "Wind Charge Rod", contentX, cardY, cardW));
            addRenderableWidget(rodCard(Rod.MOB_SPAWNER, "Mob Spawner Rod", contentX + cardW + gap, cardY, cardW));
            addRenderableWidget(rodCard(Rod.PORTAL_LINK, "Portal Link Rod", contentX + (cardW + gap) * 2, cardY, cardW));
            addRenderableWidget(Button.builder(Component.literal("Customize selected"), b -> {
                customizing = true;
                rebuildWidgets();
            }).bounds(contentX + contentW - 148, top + 116, 148, 22).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("< Back"), b -> {
                customizing = false;
                rebuildWidgets();
            }).bounds(contentX, top + 48, 76, 22).build());

            int settingsY = top + 112;
            if (selectedRod == Rod.PORTAL_LINK) {
                addRenderableWidget(Button.builder(distanceText(), b -> {
                    portalDistance = portalDistance >= 10 ? 5 : portalDistance + 1;
                    b.setMessage(distanceText());
                }).bounds(contentX, settingsY, contentW, 24).build());
            } else if (selectedRod == Rod.MOB_SPAWNER) {
                addRenderableWidget(Button.builder(mobText(1, mobOneIndex), b -> {
                    mobOneIndex = (mobOneIndex + 1) % 8;
                    b.setMessage(mobText(1, mobOneIndex));
                }).bounds(contentX, settingsY, contentW, 24).build());
                addRenderableWidget(Button.builder(mobText(2, mobTwoIndex), b -> {
                    mobTwoIndex = (mobTwoIndex + 1) % 9;
                    b.setMessage(mobText(2, mobTwoIndex));
                }).bounds(contentX, settingsY + 31, contentW, 24).build());
                addRenderableWidget(Button.builder(mobText(3, mobThreeIndex), b -> {
                    mobThreeIndex = (mobThreeIndex + 1) % 9;
                    b.setMessage(mobText(3, mobThreeIndex));
                }).bounds(contentX, settingsY + 62, contentW, 24).build());
                addRenderableWidget(Button.builder(totalText(), b -> {
                    mobTotal = mobTotal >= 30 ? 1 : mobTotal + 1;
                    b.setMessage(totalText());
                }).bounds(contentX, settingsY + 93, contentW, 24).build());
            } else {
                addRenderableWidget(Button.builder(Component.literal("No settings available"), b -> {}).bounds(contentX, settingsY, contentW, 24).build());
            }

            addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
                RodConfig.setPortalDistance(portalDistance);
                RodConfig.setMobTotal(mobTotal);
                RodConfig.mobOne = mobId(mobOneIndex);
                RodConfig.mobTwo = mobId(mobTwoIndex);
                RodConfig.mobThree = mobId(mobThreeIndex);
                customizing = false;
                rebuildWidgets();
            }).bounds(contentX + contentW - 92, top + panelHeight() - 48, 92, 22).build());
        }
    }

    private Button rodCard(Rod rod, String name, int x, int y, int w) {
        return Button.builder(Component.literal((selectedRod == rod ? "◆ " : "") + name), b -> {
            selectedRod = rod;
            rebuildWidgets();
        }).bounds(x, y, w, 38).build();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && selected == Category.RODS && !customizing) {
            int left = contentLeft();
            int top = panelTop() + panelHeight() - 92;
            int gap = 8;
            int cardW = (contentWidth() - gap * 2) / 3;
            if (mouseY >= top && mouseY <= top + 38) {
                if (mouseX >= left && mouseX < left + cardW) selectedRod = Rod.WIND_CHARGE;
                else if (mouseX >= left + cardW + gap && mouseX < left + cardW * 2 + gap) selectedRod = Rod.MOB_SPAWNER;
                else if (mouseX >= left + (cardW + gap) * 2 && mouseX <= left + contentWidth()) selectedRod = Rod.PORTAL_LINK;
                else return super.mouseClicked(mouseX, mouseY, button);
                customizing = true;
                rebuildWidgets();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private Component distanceText() { return Component.literal("Portal distance: " + portalDistance + " blocks"); }
    private Component totalText() { return Component.literal("Total mobs: " + mobTotal); }
    private Component mobText(int slot, int index) { return Component.literal("Mob " + slot + ": " + MOBS[index]); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = panelLeft();
        int top = panelTop();
        int pw = panelWidth();
        int ph = panelHeight();
        int side = sideWidth();
        int contentX = contentLeft();
        int contentW = contentWidth();

        graphics.fill(left, top, left + pw, top + ph, 0xE814171E);
        graphics.fill(left, top, left + side, top + ph, 0xF20F1218);
        graphics.fill(left + side, top, left + side + 1, top + ph, 0xFF343947);
        if (selected == Category.RODS && !customizing) {
            graphics.fill(contentX, top + 78, contentX + contentW, top + 154, 0xFF242A35);
            int cardY = top + ph - 92;
            graphics.fill(contentX, cardY - 12, contentX + contentW, cardY + 42, 0xFF191D26);
        } else if (selected == Category.RODS) {
            graphics.fill(contentX, top + 102, contentX + contentW, top + ph - 60, 0xFF242A35);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.text(font, Component.literal("REWRITE SMP"), left + 14, top + 16, 0xFFFFFFFF);
        graphics.text(font, Component.literal("CATEGORIES"), left + 12, top + 39, 0xFF929BAA);
        if (selected == Category.RODS) {
            String heading = customizing ? rodName() + " Settings" : "Rods";
            graphics.text(font, Component.literal(heading), contentX, top + 20, 0xFFFFFFFF);
            if (!customizing) {
                graphics.text(font, Component.literal("Select a rod. Right-click its card to customize."), contentX, top + 48, 0xFFB5BBC7);
                graphics.text(font, Component.literal(rodName()), contentX + 12, top + 91, 0xFFFFFFFF);
                graphics.text(font, Component.literal(rodDescription()), contentX + 12, top + 113, 0xFFB5BBC7);
                graphics.text(font, Component.literal("SELECTED"), contentX + contentW - 62, top + 91, 0xFFB69AFF);
                int cardY = top + ph - 92;
                graphics.text(font, Component.literal("AVAILABLE RODS"), contentX + 8, cardY - 4, 0xFF929BAA);
            } else {
                graphics.text(font, Component.literal("Change the settings for this rod below."), contentX, top + 78, 0xFFB5BBC7);
            }
        } else {
            graphics.text(font, Component.literal(selected.name()), contentX, top + 20, 0xFFFFFFFF);
            graphics.centeredText(font, Component.literal("There are nothing in here."), contentX + contentW / 2, top + ph / 2, 0xFFB5BBC7);
        }
    }

    private String rodName() {
        return switch (selectedRod) {
            case WIND_CHARGE -> "Wind Charge Rod";
            case MOB_SPAWNER -> "Mob Spawner Rod";
            case PORTAL_LINK -> "Portal Link Rod";
        };
    }

    private String rodDescription() {
        return switch (selectedRod) {
            case WIND_CHARGE -> "A powerful rod with a wind-based effect.";
            case MOB_SPAWNER -> "Choose the mobs and how many to summon.";
            case PORTAL_LINK -> "Link a player, then place a lasting Nether portal.";
        };
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
