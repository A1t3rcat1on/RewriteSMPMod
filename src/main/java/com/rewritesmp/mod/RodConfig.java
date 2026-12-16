package com.rewritesmp.mod;

public final class RodConfig {
    public static int portalDistance = 8;
    public static int mobTotal = 20;
    public static String mobOne = "minecraft:warden";
    public static String mobTwo = "minecraft:zombie";
    public static String mobThree = "none";

    private RodConfig() {}

    public static void setPortalDistance(int value) {
        portalDistance = Math.max(1, Math.min(128, value));
    }

    public static void setMobTotal(int value) {
        mobTotal = Math.max(1, Math.min(30, value));
    }
}
