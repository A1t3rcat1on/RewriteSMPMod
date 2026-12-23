package com.rewritesmp.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RodConfigScreen extends Screen {
    private enum Category { HOME, ITEMS, RODS, TEAMS }
    private enum Rod { WIND_CHARGE, MOB_SPAWNER, PORTAL_LINK }

    private Category selected = Category.HOME;
    private Rod selectedRod = Rod.WIND_CHARGE;
    private boolean customizing;
    private boolean rodSelected;
    private int portalDistance = RodConfig.portalDistance;
    private int mobTotal = RodConfig.mobTotal;
    private int mobOneIndex, mobTwoIndex, mobThreeIndex;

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

    private int panelWidth() { return Math.min(680, width - 48); }
    private int panelHeight() { return Math.min(500, height - 48); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int sidebar() { return customizing ? 0 : 174; }
    private int mainX() { return left() + sidebar() + 28; }
    private int mainW() { return panelWidth() - sidebar() - 56; }
    private int cardsY() { return top() + panelHeight() - 132; }
    private int popupY() { return cardsY() + 66; }
    private int cardGap() { return 12; }
    private int cardW() { return (mainW() - cardGap() * 2) / 3; }

    @Override
    protected void init() {
        // This screen uses custom-drawn controls rather than Minecraft's default button widgets.
        clearWidgets();
    }

    private void save() {
        RodConfig.setPortalDistance(portalDistance);
        RodConfig.setMobTotal(mobTotal);
        RodConfig.mobOne = mobId(mobOneIndex);
        RodConfig.mobTwo = mobId(mobTwoIndex);
        RodConfig.mobThree = mobId(mobThreeIndex);
        customizing = false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        if (!customizing && mx >= left() + 12 && mx <= left() + sidebar() - 12) {
            int navY = top() + 104;
            if (my >= navY && my < navY + 4 * 46) {
                int index = (int) ((my - navY) / 46);
                selected = Category.values()[index];
                if (selected != Category.RODS) customizing = false;
                return true;
            }
        }

        if (selected == Category.ITEMS && button == 0
                && mx >= mainX() + mainW() - 164 && mx <= mainX() + mainW()
                && my >= top() + panelHeight() - 110 && my <= top() + panelHeight() - 68) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.connection != null) {
                mc.player.connection.sendCommand(SpecialItems.riftsEyeGiveCommand());
            }
            return true;
        }

        if (selected == Category.RODS) {
            int y = cardsY();
            int x = mainX();
            if (my >= y && my <= y + 62) {
                int index = (int) ((mx - x) / (cardW() + cardGap()));
                if (mx >= x && index >= 0 && index < 3 && mx < x + mainW()) {
                    selectedRod = Rod.values()[index];
                    rodSelected = true;
                    if (button == 1) customizing = true;
                    return true;
                }
            }

            if (rodSelected && button == 0 && my >= popupY() && my <= popupY() + 44) {
                int selectedIndex = selectedRod.ordinal();
                int rx = mainX() + selectedIndex * (cardW() + cardGap());
                int half = cardW() / 2;
                if (mx >= rx && mx <= rx + half) {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null && mc.player.connection != null) {
                        String[] rodTypes = {"wind_charge", "mob_spawner", "portal_link"};
                        String[] rodNames = {"Wind Charge Rod", "Mob Spawner Rod", "Portal Link Rod"};
                        mc.player.connection.sendCommand("give @s minecraft:fishing_rod[custom_data={rewritesmp_rod:\""+ rodTypes[selectedIndex] +"\"},custom_name='{\"text\":\""+ rodNames[selectedIndex] +"\",\"italic\":false}']");
                    }
                    return true;
                }
                if (mx > rx + half && mx <= rx + cardW()) {
                    customizing = true;
                    return true;
                }
            }

            if (customizing) {
                int sx = mainX();
                int sw = mainW();
                int sy = top() + 164;
                if (button == 0 && mx >= sx && mx <= sx + sw) {
                    if (selectedRod == Rod.PORTAL_LINK && my >= sy && my <= sy + 58) {
                        portalDistance = portalDistance >= 10 ? 5 : portalDistance + 1;
                        return true;
                    }
                    if (selectedRod == Rod.MOB_SPAWNER) {
                        if (my >= sy && my <= sy + 48) mobOneIndex = (mobOneIndex + 1) % 8;
                        else if (my >= sy + 60 && my <= sy + 108) mobTwoIndex = (mobTwoIndex + 1) % 9;
                        else if (my >= sy + 120 && my <= sy + 168) mobThreeIndex = (mobThreeIndex + 1) % 9;
                        else if (my >= sy + 180 && my <= sy + 228) mobTotal = mobTotal >= 30 ? 1 : mobTotal + 1;
                        else if (my >= top() + panelHeight() - 154 && my <= top() + panelHeight() - 104) {
                            save();
                        } else return super.mouseClicked(event, doubleClick);
                        return true;
                    }
                }
                if (button == 0 && my >= top() + panelHeight() - 154 && my <= top() + panelHeight() - 104
                        && mx >= mainX() + mainW() - 164) {
                    save();
                    return true;
                }
            } else if (button == 0 && my >= top() + 124 && my <= top() + 174
                    && mx >= mainX() + mainW() - 190) {
                customizing = true;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    private void text(GuiGraphicsExtractor g, String value, int x, int y, int color) {
        g.text(font, Component.literal(value), x, y, color);
    }

    private void centered(GuiGraphicsExtractor g, String value, int x, int y, int color) {
        g.centeredText(font, Component.literal(value), x, y, color);
    }

    private void control(GuiGraphicsExtractor g, String label, String value, int x, int y, int w) {
        panel(g, x, y, w, 48, 0xFF202633);
        panel(g, x, y, 3, 48, 0xFF8B78FF);
        text(g, label.toUpperCase(), x + 18, y + 8, 0xFF929DB0);
        text(g, value, x + 18, y + 25, 0xFFF2F4FA);
        text(g, "›", x + w - 28, y + 17, 0xFFB7A9FF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        panel(g, 0, 0, width, height, 0xB9000000);
        panel(g, x, y, w, h, 0xF20D111A);
        panel(g, x, y, w, 3, 0xFF8B78FF);

        if (!customizing) {
            panel(g, x, y, sidebar(), h, 0xFF111722);
            panel(g, x + sidebar(), y + 24, 1, h - 48, 0xFF293242);
            text(g, "REWRITE", x + 22, y + 28, 0xFFF4F5FA);
            text(g, "SMP CONTROL", x + 22, y + 47, 0xFF8E9AAF);
            text(g, "WORKSPACE", x + 22, y + 82, 0xFF758198);
            String[] names = {"Home", "Items", "Rods", "Teams"};
            for (int i = 0; i < names.length; i++) {
                int ny = y + 104 + i * 46;
                if (selected.ordinal() == i) {
                    panel(g, x + 12, ny, sidebar() - 24, 36, 0xFF29243D);
                    panel(g, x + 12, ny, 3, 36, 0xFF9A85FF);
                }
                text(g, names[i], x + 28, ny + 12,
                        selected.ordinal() == i ? 0xFFFFFFFF : 0xFF9BA6B8);
            }
        }

        int cx = mainX(), cw = mainW();
        if (selected == Category.ITEMS) {
            text(g, "ITEMS", cx, y + 36, 0xFFF4F5FA);
            text(g, "Custom Rewrite SMP items.", cx, y + 64, 0xFF929DB0);
            panel(g, cx, y + 100, cw, 144, 0xFF171E2A);
            panel(g, cx, y + 100, 3, 144, 0xFF9A85FF);
            text(g, "RIFTS EYE", cx + 20, y + 120, 0xFFF5F6FB);
            text(g, "Reveals nearby players for 10 seconds.", cx + 20, y + 151, 0xFFB8C1D0);
            text(g, "50 block range  •  20 second cooldown", cx + 20, y + 174, 0xFF929DB0);
            text(g, "Eye of Ender appearance  •  Enchanted glint", cx + 20, y + 197, 0xFF929DB0);
            int receiveY = y + h - 110;
            panel(g, cx + cw - 164, receiveY, 164, 42, 0xFF806BE8);
            centered(g, "RECEIVE", cx + cw - 82, receiveY + 16, 0xFFFFFFFF);
            return;
        }

        if (selected != Category.RODS) {
            text(g, selected.name(), cx, y + 36, 0xFFF4F5FA);
            centered(g, "There are nothing in here.", cx + cw / 2, y + h / 2, 0xFF9BA6B8);
            return;
        }

        if (customizing) {
            // Focus mode: only the active rod's settings and the persistent rod selector remain.
            text(g, "ROD CONFIGURATION", cx, y + 34, 0xFF9A86FF);
            text(g, rodName(), cx, y + 66, 0xFFF5F6FB);
            text(g, "Change the settings below.", cx, y + 91, 0xFF929DB0);

            int sy = y + 164;
            if (selectedRod == Rod.PORTAL_LINK) {
                control(g, "PORTAL DISTANCE", portalDistance + " blocks  (5–10)", cx, sy, cw);
            } else if (selectedRod == Rod.MOB_SPAWNER) {
                control(g, "MOB SLOT 01", MOBS[mobOneIndex], cx, sy, cw);
                control(g, "MOB SLOT 02", MOBS[mobTwoIndex], cx, sy + 60, cw);
                control(g, "MOB SLOT 03", MOBS[mobThreeIndex], cx, sy + 120, cw);
                control(g, "TOTAL SUMMONS", String.valueOf(mobTotal), cx, sy + 180, cw);
            } else {
                panel(g, cx, sy, cw, 48, 0xFF202633);
                text(g, "NO CUSTOM OPTIONS YET", cx + 18, sy + 18, 0xFF929DB0);
            }
            int saveY = y + h - 154;
            panel(g, cx + cw - 164, saveY, 164, 42, 0xFF806BE8);
            centered(g, "SAVE CHANGES", cx + cw - 82, saveY + 16, 0xFFFFFFFF);
        } else {
            text(g, "RODS", cx, y + 36, 0xFFF4F5FA);
            text(g, "Select a rod below. Right-click to customize.", cx, y + 64, 0xFF929DB0);
            if (rodSelected) {
                panel(g, cx, y + 100, cw, 112, 0xFF171E2A);
                text(g, "SELECTED ROD", cx + 20, y + 119, 0xFF9A86FF);
                text(g, rodName(), cx + 20, y + 145, 0xFFF5F6FB);
                text(g, rodDescription(), cx + 20, y + 171, 0xFF929DB0);
            }
        }

        int cy = cardsY();
        panel(g, x + 16, cy - 16, w - 32, 1, 0xFF303A4A);
        String[] rods = {"Wind Charge", "Mob Spawner", "Portal Link"};
        for (int i = 0; i < 3; i++) {
            int rx = cx + i * (cardW() + cardGap());
            boolean active = selectedRod.ordinal() == i;
            panel(g, rx, cy, cardW(), 62, active ? 0xFF302A49 : 0xFF1B2330);
            if (active) panel(g, rx, cy, cardW(), 2, 0xFF9A85FF);
            text(g, "0" + (i + 1), rx + 14, cy + 13, 0xFF8D82C4);
            text(g, rods[i], rx + 14, cy + 34, active ? 0xFFFFFFFF : 0xFFB8C1D0);
            if (active && rodSelected) text(g, "SELECTED", rx + cardW() - 66, cy + 13, 0xFFB8A9FF);
            if (active && rodSelected) {
                int py = popupY();
                panel(g, rx, py, cardW(), 44, 0xFF252D3B);
                panel(g, rx + 2, py + 2, cardW() / 2 - 3, 40, 0xFF806BE8);
                panel(g, rx + cardW() / 2 + 1, py + 2, cardW() / 2 - 3, 40, 0xFF394354);
                centered(g, "RECEIVE", rx + cardW() / 4, py + 17, 0xFFFFFFFF);
                centered(g, "CUSTOMIZE", rx + cardW() * 3 / 4, py + 17, 0xFFFFFFFF);
            }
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
