package dev.vantage.module.combat;

/** The arithmetic behind the combat panels, without game classes so that it can be tested. */
public final class CombatMath {
    private CombatMath() {}

    /** Seconds until the attack is fully charged: {@code scale} is how charged it is (0 to 1), {@code delayTicks} how long a full charge takes. */
    public static double secondsLeft(float scale, float delayTicks) {
        return Math.max(0, 1 - scale) * Math.max(0, delayTicks) / 20.0;
    }

    /** Distance from a point to the nearest point of a box, 0 when the point is inside it. */
    public static double distanceToBox(double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double dx = Math.max(0, Math.max(minX - x, x - maxX));
        double dy = Math.max(0, Math.max(minY - y, y - maxY));
        double dz = Math.max(0, Math.max(minZ - z, z - maxZ));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Whether the direction (tx, ty, tz) lies inside a cone of {@code degrees} (the full angle) around the look vector, which has length 1. */
    public static boolean inField(double lx, double ly, double lz, double tx, double ty, double tz, double degrees) {
        double length = Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (degrees >= 360 || length < 1e-6) return true;
        return (lx * tx + ly * ty + lz * tz) / length >= Math.cos(Math.toRadians(degrees / 2));
    }

    /** The slot number in the player's own inventory screen for an inventory slot from 0 to 35: the hotbar (0 to 8) comes last there, at 36. */
    public static int menuSlot(int inventorySlot) {
        return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
    }
}
