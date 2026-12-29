package com.czqwq.EZNuclear.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.util.ChunkCoordinates;

import org.junit.Test;

public class PendingMeltdownDetonatedTest {

    private static ChunkCoordinates at(int x, int y, int z) {
        return new ChunkCoordinates(x, y, z);
    }

    @Test
    public void markDetonatedIsScopedByPositionAndDimension() {
        PendingMeltdown.markDetonated(at(11, 64, -23), 248);

        assertTrue(PendingMeltdown.isDetonated(at(11, 64, -23), 248));
        assertFalse(PendingMeltdown.isDetonated(at(11, 64, -23), 0));
        assertFalse(PendingMeltdown.isDetonated(at(12, 64, -23), 248));
    }

    @Test
    public void shouldSuppressIsFalseForUnmarkedPosition() {
        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(100, 64, 100), 248, false));
        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(101, 64, 100), 248, true));
    }

    @Test
    public void shouldSuppressIsTrueWhenMarkedAndNoReactorTilePresent() {
        PendingMeltdown.markDetonated(at(200, 64, 200), 248);

        assertTrue(PendingMeltdown.shouldSuppressRepeatMeltdown(at(200, 64, 200), 248, false));
        // 抑制不消耗登记：旧实例下一次再调用仍然要被拦住
        assertTrue(PendingMeltdown.shouldSuppressRepeatMeltdown(at(200, 64, 200), 248, false));
        assertTrue(PendingMeltdown.isDetonated(at(200, 64, 200), 248));
    }

    @Test
    public void shouldSuppressReleasesWhenReactorTilePresent() {
        PendingMeltdown.markDetonated(at(300, 64, 300), 248);

        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(300, 64, 300), 248, true));
        assertFalse(PendingMeltdown.isDetonated(at(300, 64, 300), 248));
        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(300, 64, 300), 248, false));
    }
}
