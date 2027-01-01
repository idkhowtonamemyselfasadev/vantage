package dev.vantage.module.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CombatMathTest {
    @Test
    void secondsLeftRunsDownToZero() {
        assertEquals(0.625, CombatMath.secondsLeft(0, 12.5f), 1e-6); // a sword: 1.6 attacks a second
        assertEquals(0.3125, CombatMath.secondsLeft(0.5f, 12.5f), 1e-6);
        assertEquals(0, CombatMath.secondsLeft(1, 12.5f));
        assertEquals(0, CombatMath.secondsLeft(1.2f, 12.5f));
    }

    @Test
    void distanceIsToTheNearestPointOfTheBox() {
        // a player-sized box standing at the origin
        assertEquals(2.7, box(3, 1.62, 0), 1e-9);
        assertEquals(1.2, box(0, 3, 0), 1e-9);
        assertEquals(5, box(3.3, 1, 4.3), 1e-9); // past an edge: 3, 4, 5
    }

    @Test
    void insideTheBoxIsZero() {
        assertEquals(0, box(0.1, 1, 0.1));
    }

    @Test
    void fieldIsTheFullAngle() {
        assertTrue(CombatMath.inField(0, 0, 1, 1, 0, 1.01, 90)); // just under 45 degrees to the side
        assertFalse(CombatMath.inField(0, 0, 1, 1.01, 0, 1, 90));
        assertFalse(CombatMath.inField(0, 0, 1, 0, 0, -1, 350));
        assertTrue(CombatMath.inField(0, 0, 1, 0, 0, -1, 360));
        assertTrue(CombatMath.inField(0, 0, 1, 0, 0, 0, 10)); // standing in the target
    }

    @Test
    void hotbarComesLastInTheInventoryScreen() {
        assertEquals(36, CombatMath.menuSlot(0));
        assertEquals(44, CombatMath.menuSlot(8));
        assertEquals(9, CombatMath.menuSlot(9));
        assertEquals(35, CombatMath.menuSlot(35));
    }

    private static double box(double x, double y, double z) {
        return CombatMath.distanceToBox(x, y, z, -0.3, 0, -0.3, 0.3, 1.8, 0.3);
    }
}
