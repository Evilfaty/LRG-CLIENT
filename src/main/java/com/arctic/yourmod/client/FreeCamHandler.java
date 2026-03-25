package com.arctic.yourmod.client;

import com.arctic.yourmod.FreeCamConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Vec3d;

/**
 * "FreeCam" without requiring any external mod.
 *
 * True freecam (camera moves independently) implemented by:
 * - spawning a small dummy entity client-side
 * - redirecting the camera to that entity via {@link MinecraftClient#setCameraEntity(Entity)}
 * - moving only the dummy entity based on WASD + jump/sneak relative to view rotation
 * - freezing the real player to prevent movement / falling
 */
public final class FreeCamHandler {
    private static boolean enabled;
    private static boolean prevNoGravity;
    private static boolean prevNoClip;
    private static Vec3d prevVelocity = Vec3d.ZERO;
    private static float prevFallDistance;

    private static Entity prevCameraEntity;
    private static ArmorStandEntity cameraEntity;
    private static Vec3d frozenPlayerPos;

    private FreeCamHandler() {
    }

    public static void tick(MinecraftClient client) {
        if (client == null) {
            return;
        }

        boolean desired = FreeCamConfig.isEnabled() && ClientModuleGate.effectsEnabled();
        if (!desired) {
            restoreIfNeeded(client);
            return;
        }

        if (client.player == null || client.world == null) {
            return;
        }

        // Lazily snapshot + create dummy camera entity.
        if (!enabled) {
            enabled = true;
            prevNoGravity = client.player.hasNoGravity();
            prevNoClip = client.player.noClip;
            prevVelocity = client.player.getVelocity();
            prevFallDistance = client.player.fallDistance;

            prevCameraEntity = client.getCameraEntity();
            frozenPlayerPos = client.player.getPos();

            // Spawn a dummy entity at the player's eye position.
            Vec3d eye = client.player.getEyePos();
            cameraEntity = new ArmorStandEntity(client.world, eye.x, eye.y, eye.z);
            cameraEntity.setInvisible(true);
            cameraEntity.setNoGravity(true);
            cameraEntity.setVelocity(Vec3d.ZERO);
            // Initial camera orientation comes from the player at enable time.
            cameraEntity.setYaw(client.player.getYaw());
            cameraEntity.setPitch(client.player.getPitch());

            // Add to world so client can treat it as a real render/camera target.
            client.world.addEntity(cameraEntity);

            client.setCameraEntity(cameraEntity);
        }

        // Freeze the real player.
        client.player.setNoGravity(true);
        client.player.noClip = true;
        client.player.fallDistance = 0.0f;
        client.player.setPos(frozenPlayerPos.x, frozenPlayerPos.y, frozenPlayerPos.z);
        client.player.setVelocity(Vec3d.ZERO);

        // Avoid moving camera while configuring/using GUIs.
        if (client.currentScreen != null) {
            cameraEntity.setVelocity(Vec3d.ZERO);
            return;
        }

        // Move dummy camera based on movement keys + current view rotation.
        // Use the camera entity's rotation (mouse input rotates the camera, not the frozen player).
        Vec3d look = cameraEntity.getRotationVec(1.0f);
        Vec3d up = new Vec3d(0.0, 1.0, 0.0);
        Vec3d right = look.crossProduct(up);
        if (right.lengthSquared() > 0.00001) {
            right = right.normalize();
        } else {
            right = Vec3d.ZERO;
        }

        Vec3d move = Vec3d.ZERO;
        if (client.options != null) {
            if (client.options.forwardKey.isPressed()) {
                move = move.add(look);
            }
            if (client.options.backKey.isPressed()) {
                move = move.subtract(look);
            }
            if (client.options.rightKey.isPressed()) {
                move = move.add(right);
            }
            if (client.options.leftKey.isPressed()) {
                move = move.subtract(right);
            }
            if (client.options.jumpKey.isPressed()) {
                move = move.add(up);
            }
            if (client.options.sneakKey.isPressed()) {
                move = move.subtract(up);
            }
        }

        if (move.lengthSquared() > 0.00001) {
            move = move.normalize();
        }

        double speedPerTick = FreeCamConfig.getSpeed() / 20.0d;
        Vec3d delta = move.multiply(speedPerTick);

        Vec3d pos = cameraEntity.getPos();
        cameraEntity.setPos(pos.x + delta.x, pos.y + delta.y, pos.z + delta.z);

        // Orientation is controlled by mouse input on the camera entity.
    }

    private static void restoreIfNeeded(MinecraftClient client) {
        if (!enabled) {
            return;
        }
        if (client == null || client.player == null) {
            enabled = false;
            return;
        }

        // Restore camera first so further entity operations don't matter.
        try {
            if (prevCameraEntity != null) {
                client.setCameraEntity(prevCameraEntity);
            } else {
                client.setCameraEntity(client.player);
            }
        } catch (Exception ignored) {
        }

        // Restore real player state.
        client.player.setNoGravity(prevNoGravity);
        client.player.noClip = prevNoClip;
        client.player.fallDistance = prevFallDistance;
        if (frozenPlayerPos != null) {
            client.player.setPos(frozenPlayerPos.x, frozenPlayerPos.y, frozenPlayerPos.z);
        }
        client.player.setVelocity(prevVelocity);

        // Remove dummy entity.
        try {
            if (cameraEntity != null) {
                cameraEntity.discard();
            }
        } catch (Exception ignored) {
        } finally {
            cameraEntity = null;
            prevCameraEntity = null;
            frozenPlayerPos = null;
            enabled = false;
        }
    }
}

