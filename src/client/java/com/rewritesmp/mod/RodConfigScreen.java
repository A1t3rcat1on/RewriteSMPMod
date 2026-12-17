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
        int top = height / 2 - 76;

        addRenderableWidget(Button.builder(Component.literal("Home"), b -> {
            selected = Category.HOME;
            customizing = false;
            rebuildWidgets();
        }).bounds(8, 35, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Items"), b -> {
            selected = Category.ITEMS;
            customizing = false;
            rebuildWidgets();
        }).bounds(8, 59, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Rods"), b -> {
            selected = Category.RODS;
            customizing = false;
            rebuildWidgets();
        }).bounds(8, 83, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Teams"), b -> {
            selected = Category.TEAMS;
            customizing = false;
            rebuildWidgets();
        }).bounds(8, 107, 96, 20).build());

        if (selected == Category.RODS && !customizing) {
            addRenderableWidget(rodButton(Rod.WIND_CHARGE, "Wind Charge Rod", centerX, top));
            addRenderableWidget(rodButton(Rod.MOB_SPAWNER, "Mob Spawner Rod", centerX, top + 30));
            addRenderableWidget(rodButton(Rod.PORTAL_LINK, "Portal Link Rod", centerX, top + 60));
            addRenderableWidget(Button.builder(Component.literal("Customize selected rod"), b -> {
                customizing = true;
                rebuildWidgets();
            }).bounds(centerX - 100, top + 104, 200, 20).build());
        } else if (selected == Category.RODS) {
            addRenderableWidget(Button.builder(Component.literal("< Back to rods"), b -> {
                customizing = false;
                rebuildWidgets();
            }).bounds(centerX - 145, top - 28, 100, 20).build());

            if (selectedRod == Rod.PORTAL_LINK) {
                addRenderableWidget(Button.builder(distanceText(), b -> {
                    portalDistance = portalDistance >= 10 ? 5 : portalDistance + 1;
                    b.setMessage(distanceText());
                }).bounds(centerX - 145, top + 4, 290, 20).build());
            } else if (selectedRod == Rod.MOB_SPAWNER) {
                addRenderableWidget(Button.builder(mobText(1, mobOneIndex), b -> {
                    mobOneIndex = (mobOneIndex + 1) % 8;
                    b.setMessage(mobText(1, mobOneIndex));
                }).bounds(centerX - 145, top + 4, 290, 20).build());
                addRenderableWidget(Button.builder(mobText(2, mobTwoIndex), b -> {
                    mobTwoIndex = (mobTwoIndex + 1) % 9;
                    b.setMessage(mobText(2, mobTwoIndex));
                }).bounds(centerX - 145, top + 30, 290, 20).build());
                addRenderableWidget(Button.builder(mobText(3, mobThreeIndex), b -> {
                    mobThreeIndex = (mobThreeIndex + 1) % 9;
                    b.setMessage(mobText(3, mobThreeIndex));
                }).bounds(centerX - 145, top + 56, 290, 20).build());
                addRenderableWidget(Button.builder(totalText(), b -> {
                    mobTotal = mobTotal >= 30 ? 1 : mobTotal + 1;
                    b.setMessage(totalText());
                }).bounds(centerX - 145, top + 82, 290, 20).build());
            } else {
                // The Wind Charge Rod currently has no configurable options.
            }

            addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
                RodConfig.setPortalDistance(portalDistance);
                RodConfig.setMobTotal(mobTotal);
                RodConfig.mobOne = mobId(mobOneIndex);
                RodConfig.mobTwo = mobId(mobTwoIndex);
                RodConfig.mobThree = mobId(mobThreeIndex);
                customizing = false;
                rebuildWidgets();
            }).bounds(centerX - 65, top + 116, 130, 20).build());
        }
    }

    private Button rodButton(Rod rod, String name, int centerX, int y) {
        String prefix = selectedRod == rod ? "> " : "";
        return Button.builder(Component.literal(prefix + name), b -> {
            selectedRod = rod;
            rebuildWidgets();
        }).bounds(centerX - 145, y, 290, 22).build();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && selected == Category.RODS && !customizing) {
            int centerX = 112 + (width - 112) / 2;
            int top = height / 2 - 76;
            if (mouseX >= centerX - 145 && mouseX <= centerX + 145) {
                if (mouseY >= top && mouseY <= top + 22) {
                    selectedRod = Rod.WIND_CHARGE;
                    customizing = true;
                    rebuildWidgets();
                    return true;
                }
                if (mouseY >= top + 30 && mouseY <= top + 52) {
                    selectedRod = Rod.MOB_SPAWNER;
                    customizing = true;
                    rebuildWidgets();
                    return true;
                }
                if (mouseY >= top + 60 && mouseY <= top + 82) {
                    selectedRod = Rod.PORTAL_LINK;
                    customizing = true;
                    rebuildWidgets();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
        graphics.text(font, Component.literal("CATEGORIES"), 10, 17, 0xFFAAAAAA);
        if (selected != Category.RODS) {
            graphics.centeredText(font, Component.literal("There are nothing in here."),
                    112 + (width - 112) / 2, height / 2, 0xFFFFFFFF);
        } else if (customizing) {
            String rodName = switch (selectedRod) {
                case WIND_CHARGE -> "Wind Charge Rod";
                case MOB_SPAWNER -> "Mob Spawner Rod";
                case PORTAL_LINK -> "Portal Link Rod";
            };
            graphics.centeredText(font, Component.literal(rodName + " customization"), width / 2, height / 2 - 104, 0xFFFFFFFF);
            if (selectedRod == Rod.WIND_CHARGE) {
                graphics.centeredText(font, Component.literal("No customization options yet."), width / 2, height / 2, 0xFFFFFFFF);
            }
        } else {
            graphics.centeredText(font, Component.literal("Select a rod. Right-click it to customize."),
                    112 + (width - 112) / 2, height / 2 - 104, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
