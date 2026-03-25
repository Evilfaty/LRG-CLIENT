package com.arctic.yourmod.mixin;

import com.arctic.yourmod.HitboxExpanderConfig;
import com.arctic.yourmod.client.ClientModuleGate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void yourmod$expandOtherPlayersHitbox(CallbackInfoReturnable<Box> cir) {
        if (!HitboxExpanderConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
            return;
        }
        Entity self = (Entity) (Object) this;
        if (!(self instanceof PlayerEntity)) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && self.getId() == mc.player.getId()) {
            return;
        }
        float e = HitboxExpanderConfig.getExpandBlocks();
        if (e <= 0f) {
            return;
        }
        cir.setReturnValue(cir.getReturnValue().expand(e, e, e));
    }
}
