package com.arctic.yourmod.client;

import com.arctic.yourmod.TriggerbotConfig;
import com.arctic.yourmod.mixin.MinecraftClientMixin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Tick logic adapted from external TBot / {@code CachingPredicates}-style triggerbot (crosshair players, slot gate, delay).
 */
public final class TriggerbotHandler {

    private static long lastAttackTimeMs;
    private static boolean wasOnCorrectSlot;
    private static boolean prevEnabled;

    private TriggerbotHandler() {
    }

    public static void tick(MinecraftClient client) {
        if (!TriggerbotConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
            prevEnabled = false;
            return;
        }
        if (!prevEnabled) {
            lastAttackTimeMs = 0L;
            wasOnCorrectSlot = false;
        }
        prevEnabled = true;

        if (client.world == null || client.player == null || client.currentScreen != null) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (player.isUsingItem() && player.getActiveHand() == Hand.MAIN_HAND) {
            return;
        }

        int requiredSlotIndex = TriggerbotConfig.getHotbarSlot() - 1;
        int currentSlot = player.getInventory().selectedSlot;
        boolean onCorrectSlot = currentSlot == requiredSlotIndex;
        boolean justSwitchedToCorrectSlot = !wasOnCorrectSlot && onCorrectSlot;
        wasOnCorrectSlot = onCorrectSlot;

        if (!onCorrectSlot) {
            return;
        }

        Entity target = getCrosshairTarget(client);
        long now = System.currentTimeMillis();
        long delayMs = (long) (TriggerbotConfig.getDelayTicks() * 50L);

        if (target != null
                && now - lastAttackTimeMs >= delayMs
                && (justSwitchedToCorrectSlot || player.getAttackCooldownProgress(0.5f) >= COOLDOWN_READY)
                && isValidTarget(target)
                && (!TriggerbotConfig.isPreferredCrits() || canCritical(player) || Math.random() < 0.2)) {

            performAttack(client, target);
            lastAttackTimeMs = now;
        }
    }

    private static void performAttack(MinecraftClient client, Entity target) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || target == null) {
            return;
        }

        if (TriggerbotConfig.isMouseSimulation()) {
            MinecraftClientMixin access = (MinecraftClientMixin) (Object) client;
            access.yourmod$invokeDoAttack();
        } else {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
        }

        if (TriggerbotConfig.isClickSound()) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 0.35f));
        }
    }

    private static boolean canCritical(ClientPlayerEntity player) {
        return !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                && player.fallDistance > 0.0F;
    }

    private static Entity getCrosshairTarget(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult) hit).getEntity();
        }
        return null;
    }

    private static boolean isValidTarget(Entity entity) {
        if (entity instanceof ArmorStandEntity) {
            return false;
        }
        if (!entity.isAlive()) {
            return false;
        }
        if (entity.isInvisible()) {
            return false;
        }
        return entity instanceof PlayerEntity;
    }

    /** {@link ClientPlayerEntity#getAttackCooldownProgress(float)} rarely equals {@code 1f} exactly. */
    private static final float COOLDOWN_READY = 0.99f;
}
