package com.arctic.yourmod.client;

import com.arctic.yourmod.AimAssistConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.AxeItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.ThreadLocalRandom;

/**
 * AA — behavior ported from external "A7" module (Hud tick style), adapted to Fabric client tick.
 */
public final class AimAssistHandler {

    private static boolean move = true;
    private static long resumeMoveAfterMs;
    private static double lastCursorX = Double.NaN;
    private static double lastCursorY;
    private static float workingYawSpeed;
    private static float workingPitchSpeed;
    private static long lastSpeedResetMs;
    private static boolean stateInit;

    private AimAssistHandler() {}

    public static void tick(MinecraftClient client) {
        if (!AimAssistConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
            stateInit = false;
            lastCursorX = Double.NaN;
            return;
        }
        if (client.player == null || client.world == null || client.currentScreen != null) {
            return;
        }

        long now = System.currentTimeMillis();
        if (!stateInit) {
            move = true;
            workingYawSpeed = AimAssistConfig.getYawSpeed();
            workingPitchSpeed = AimAssistConfig.getPitchSpeed();
            lastSpeedResetMs = now;
            stateInit = true;
        }

        if (client.getWindow() != null) {
            double[] cx = new double[1];
            double[] cy = new double[1];
            GLFW.glfwGetCursorPos(client.getWindow().getHandle(), cx, cy);
            if (!Double.isNaN(lastCursorX)) {
                if (Math.abs(cx[0] - lastCursorX) > 0.25 || Math.abs(cy[0] - lastCursorY) > 0.25) {
                    move = false;
                    resumeMoveAfterMs = now + AimAssistConfig.getWaitForMs();
                }
            }
            lastCursorX = cx[0];
            lastCursorY = cy[0];
        }

        if (!move && now >= resumeMoveAfterMs) {
            move = true;
        }

        if (now - lastSpeedResetMs >= AimAssistConfig.getSpeedChangeMs()) {
            workingYawSpeed = AimAssistConfig.getYawSpeed();
            workingPitchSpeed = AimAssistConfig.getPitchSpeed();
            lastSpeedResetMs = now;
        }

        PlayerEntity self = client.player;
        if (self.getMainHandStack().getItem() instanceof AxeItem) {
            return;
        }

        int targetSlot = AimAssistConfig.getHotbarSlot();
        if (targetSlot >= 1 && targetSlot <= 9) {
            if (self.getInventory().selectedSlot != targetSlot - 1) {
                return;
            }
        }

        if (AimAssistConfig.isOnlyOnLeftClick() && !client.options.attackKey.isPressed()) {
            return;
        }

        float radius = AimAssistConfig.getRadius();
        PlayerEntity target = findNearestPlayer(self, radius, AimAssistConfig.isSeeOnly());

        if (AimAssistConfig.isTrackerAim()) {
            LivingEntity attacking = self.getAttacking();
            if (attacking instanceof PlayerEntity ap && ap.distanceTo(self) < radius) {
                target = ap;
            }
        }

        if (target == null) {
            return;
        }

        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        Vec3d targetPos = AimAssistConfig.getPosMode() == 0
                ? target.getPos()
                : target.getLerpedPos(tickDelta);

        switch (AimAssistConfig.getAimAt()) {
            case 1 -> targetPos = targetPos.add(0, -0.5, 0);
            case 2 -> targetPos = targetPos.add(0, -1.2, 0);
            default -> {
            }
        }

        if (AimAssistConfig.isLookAtNearest()) {
            double offsetX = self.getX() - target.getX() > 0 ? 0.29 : -0.29;
            double offsetZ = self.getZ() - target.getZ() > 0 ? 0.29 : -0.29;
            targetPos = targetPos.add(offsetX, 0, offsetZ);
        }

        AimRotation rotation = getDirection(self, targetPos);
        double angleToRotation = getAngleToRotation(self, rotation);

        if (angleToRotation > AimAssistConfig.getFov() / 2.0) {
            return;
        }

        float yawStr = workingYawSpeed / 50f;
        float pitchStr = workingPitchSpeed / 50f;

        float currentYaw = self.getYaw();
        float currentPitch = self.getPitch();

        int lerp = AimAssistConfig.getLerpMode();
        float frameBoost = Math.max(0.05f, client.getRenderTickCounter().getLastFrameDuration());

        if (lerp == 1) {
            currentYaw = (float) smoothStepLerp(yawStr, self.getYaw(), (float) rotation.yaw());
            currentPitch = (float) smoothStepLerp(pitchStr, self.getPitch(), (float) rotation.pitch());
        } else if (lerp == 2) {
            currentYaw = (float) easeOutBackDegrees(self.getYaw(), rotation.yaw(), yawStr * frameBoost);
            currentPitch = (float) easeOutBackDegrees(self.getPitch(), rotation.pitch(), pitchStr * frameBoost);
        } else {
            currentYaw = lerpAa(yawStr, self.getYaw(), (float) rotation.yaw());
            currentPitch = lerpAa(pitchStr, self.getPitch(), (float) rotation.pitch());
        }

        int roll = ThreadLocalRandom.current().nextInt(1, 101);
        if (!move || roll > AimAssistConfig.getRandomization()) {
            return;
        }

        EntityHitResult lookHit = raycastEntityAlongLook(self, tickDelta, radius);

        if (AimAssistConfig.isYawAssist()) {
            if (AimAssistConfig.isStopAtTargetHorizontal()
                    && lookHit != null
                    && lookHit.getEntity() == target) {
                return;
            }
            self.setYaw(currentYaw);
        }
        if (AimAssistConfig.isPitchAssist()) {
            if (AimAssistConfig.isStopAtTargetVertical()
                    && lookHit != null
                    && lookHit.getEntity() == target) {
                return;
            }
            self.setPitch(currentPitch);
        }
    }

    private static PlayerEntity findNearestPlayer(PlayerEntity self, float radius, boolean seeOnly) {
        double rSq = (double) radius * (double) radius;
        PlayerEntity best = null;
        double bestD = Double.MAX_VALUE;
        Box box = self.getBoundingBox().expand(radius);
        for (PlayerEntity p : self.getWorld().getEntitiesByType(EntityType.PLAYER, box, LivingEntity::isAlive)) {
            if (p == self) {
                continue;
            }
            double d = self.squaredDistanceTo(p);
            if (d > rSq) {
                continue;
            }
            if (seeOnly && !self.canSee(p)) {
                continue;
            }
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    private record AimRotation(double yaw, double pitch) {}

    private static AimRotation getDirection(PlayerEntity from, Vec3d targetPos) {
        Vec3d eye = from.getEyePos();
        Vec3d d = targetPos.subtract(eye);
        double distH = Math.sqrt(d.x * d.x + d.z * d.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, distH)));
        pitch = MathHelper.clamp(pitch, -90f, 90f);
        return new AimRotation(yaw, pitch);
    }

    private static double getAngleToRotation(PlayerEntity player, AimRotation rot) {
        Vec3d cur = player.getRotationVec(1f);
        float pitchRad = (float) Math.toRadians(rot.pitch());
        float yawRad = (float) Math.toRadians(rot.yaw());
        double x = -Math.cos(pitchRad) * Math.sin(yawRad);
        double y = -Math.sin(pitchRad);
        double z = Math.cos(pitchRad) * Math.cos(yawRad);
        Vec3d want = new Vec3d(x, y, z).normalize();
        double dot = MathHelper.clamp(cur.normalize().dotProduct(want), -1.0, 1.0);
        return Math.toDegrees(Math.acos(dot));
    }

    private static float lerpAa(float delta, float start, float end) {
        return start + MathHelper.wrapDegrees(end - start) * delta;
    }

    private static double smoothStepLerp(double delta, double start, double end) {
        double t = MathHelper.clamp(delta, 0, 1);
        double s = t * t * (3 - 2 * t);
        return start + MathHelper.wrapDegrees(end - start) * s;
    }

    private static double easeOutBackDegrees(double start, double end, float speed) {
        double c1 = 1.70158;
        double c3 = 2.70158;
        double x = 1 - Math.pow(1 - (double) speed, 3);
        return start + MathHelper.wrapDegrees(end - start)
                * (1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2));
    }

    private static EntityHitResult raycastEntityAlongLook(PlayerEntity player, float tickDelta, double reach) {
        Vec3d start = player.getEyePos();
        Vec3d rot = player.getRotationVec(tickDelta);
        Vec3d end = start.add(rot.multiply(reach));
        Box search = player.getBoundingBox().stretch(rot.multiply(reach)).expand(1.0, 1.0, 1.0);
        return ProjectileUtil.raycast(player, start, end, search,
                e -> !e.isSpectator() && e.isAlive(), reach * reach);
    }
}
