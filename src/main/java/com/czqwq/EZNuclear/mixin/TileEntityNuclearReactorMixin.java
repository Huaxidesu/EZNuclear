package com.czqwq.EZNuclear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.czqwq.EZNuclear.EZNuclear;
import com.czqwq.EZNuclear.data.PendingMeltdown;

import ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric;

/**
 * 让一台反应堆实例只熔毁一次。
 *
 * <p>
 * IC2 的 {@code explode()} 不会清零 {@code heat}。若世界里同一坐标残留着第二个仍在 tick 的
 * 反应堆实例（2026-12-27 事故），它会每隔约 2 秒再次调用 {@code explode()}，
 * 而 EZNuclear 的拦截只按坐标、只在延时窗口内去重，于是形成循环核爆。
 * 这里在实例上记住「已经熔毁过」：第二次及以后的调用直接取消，返回时把 {@code heat} 归零。
 */
@Mixin(value = TileEntityNuclearReactorElectric.class, remap = false)
public class TileEntityNuclearReactorMixin {

    static {
        EZNuclear.LOG.info("[EZNuclear] TileEntityNuclearReactorMixin loaded");
    }

    @Shadow(remap = false)
    public int heat;

    /** 本实例是否已经走完过一次熔毁流程。仅内存，不写入 NBT。 */
    @Unique
    private boolean eznuclear_melted = false;

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true, remap = false)
    private void eznuclear_guardRepeatedMeltdown(CallbackInfo ci) {
        if (this.eznuclear_melted) {
            ci.cancel();
            return;
        }
        // 这是一台尚未熔毁过的反应堆：解除该坐标上一次引爆留下的位置级登记
        PendingMeltdown.releaseDetonatedFor(this);
    }

    @Inject(method = "explode", at = @At("RETURN"), remap = false)
    private void eznuclear_defuseAfterMeltdown(CallbackInfo ci) {
        if (!this.eznuclear_melted) {
            this.eznuclear_melted = true;
            this.heat = 0;
        }
    }
}
