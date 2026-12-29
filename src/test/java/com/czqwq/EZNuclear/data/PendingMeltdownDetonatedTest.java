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
        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(100, 64, 100), 248));
        assertFalse(PendingMeltdown.isDetonated(at(100, 64, 100), 248));
    }

    @Test
    public void shouldSuppressIsTrueWhenMarked() {
        PendingMeltdown.markDetonated(at(200, 64, 200), 248);

        assertTrue(PendingMeltdown.shouldSuppressRepeatMeltdown(at(200, 64, 200), 248));
        // 抑制不消耗登记：旧实例下一次再调用仍然要被拦住
        assertTrue(PendingMeltdown.shouldSuppressRepeatMeltdown(at(200, 64, 200), 248));
        assertTrue(PendingMeltdown.isDetonated(at(200, 64, 200), 248));
    }

    @Test
    public void releaseDetonatedLetsNewReactorAtSamePositionExplode() {
        PendingMeltdown.markDetonated(at(300, 64, 300), 248);

        // 新反应堆在 explode 入口处按自己的坐标解除登记
        PendingMeltdown.releaseDetonated(at(300, 64, 300), 248);

        assertFalse(PendingMeltdown.isDetonated(at(300, 64, 300), 248));
        assertFalse(PendingMeltdown.shouldSuppressRepeatMeltdown(at(300, 64, 300), 248));
    }

    @Test
    public void releaseDetonatedIsScopedByPositionAndDimension() {
        PendingMeltdown.markDetonated(at(400, 64, 400), 248);

        PendingMeltdown.releaseDetonated(at(400, 64, 400), 0);
        PendingMeltdown.releaseDetonated(at(401, 64, 400), 248);

        assertTrue(PendingMeltdown.isDetonated(at(400, 64, 400), 248));
        assertTrue(PendingMeltdown.shouldSuppressRepeatMeltdown(at(400, 64, 400), 248));
    }
}
