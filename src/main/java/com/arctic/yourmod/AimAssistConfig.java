package com.arctic.yourmod;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * AA (Aim Assist) settings — ported from external "A7" module defaults and fields.
 * Serialized as {@code v2;field0;field1;...}.
 */
public final class AimAssistConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("yourmod/AimAssist");
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("yourmod").resolve("aim_assist.txt");

    private static final String V2 = "v2";

    private static boolean enabled;
    private static boolean trackerAim;
    /** 0 = Head, 1 = Chest, 2 = Legs */
    private static int aimAt;
    private static boolean stopAtTargetVertical;
    private static boolean stopAtTargetHorizontal;
    /** Search / ray reach range (blocks). */
    private static float radius;
    private static boolean seeOnly;
    private static boolean lookAtNearest;
    /** Full cone width in degrees (max angle off crosshair), same semantics as A7. */
    private static float fov;
    private static float yawSpeed;
    private static float pitchSpeed;
    /** Period (ms) after which runtime yaw/pitch speed values reset to config. */
    private static int speedChangeMs;
    /** 0–100, apply aim only when roll succeeds. */
    private static int randomization;
    private static boolean yawAssist;
    private static boolean pitchAssist;
    /** Cooldown (ms) after mouse movement before aim applies again. */
    private static int waitForMs;
    /** 0 = Normal, 1 = Smoothstep, 2 = EaseOut */
    private static int lerpMode;
    /** 0 = Normal position, 1 = Lerped position */
    private static int posMode;
    /** 0 = any hotbar slot, 1–9 = selected slot index (1-based like vanilla hotbar). */
    private static int hotbarSlot;
    private static boolean onlyOnLeftClick;

    private AimAssistConfig() {}

    private static void applyDefaults() {
        enabled = false;
        trackerAim = false;
        aimAt = 0;
        stopAtTargetVertical = true;
        stopAtTargetHorizontal = false;
        radius = 5.0f;
        seeOnly = true;
        lookAtNearest = false;
        fov = 180.0f;
        pitchSpeed = 4.0f;
        yawSpeed = 4.0f;
        speedChangeMs = 250;
        randomization = 50;
        yawAssist = true;
        pitchAssist = true;
        waitForMs = 0;
        lerpMode = 0;
        posMode = 0;
        hotbarSlot = 0;
        onlyOnLeftClick = true;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static boolean isTrackerAim() {
        return trackerAim;
    }

    public static void setTrackerAim(boolean value) {
        trackerAim = value;
        save();
    }

    public static int getAimAt() {
        return aimAt;
    }

    public static void setAimAt(int mode) {
        aimAt = Math.max(0, Math.min(2, mode));
        save();
    }

    public static void cycleAimAt() {
        setAimAt((aimAt + 1) % 3);
    }

    public static boolean isStopAtTargetVertical() {
        return stopAtTargetVertical;
    }

    public static void setStopAtTargetVertical(boolean value) {
        stopAtTargetVertical = value;
        save();
    }

    public static boolean isStopAtTargetHorizontal() {
        return stopAtTargetHorizontal;
    }

    public static void setStopAtTargetHorizontal(boolean value) {
        stopAtTargetHorizontal = value;
        save();
    }

    public static float getRadius() {
        return radius;
    }

    public static void setRadius(float r) {
        radius = Math.max(0.1f, Math.min(100f, r));
        save();
    }

    public static boolean isSeeOnly() {
        return seeOnly;
    }

    public static void setSeeOnly(boolean value) {
        seeOnly = value;
        save();
    }

    public static boolean isLookAtNearest() {
        return lookAtNearest;
    }

    public static void setLookAtNearest(boolean value) {
        lookAtNearest = value;
        save();
    }

    public static float getFov() {
        return fov;
    }

    public static void setFov(float value) {
        fov = Math.max(5f, Math.min(360f, value));
        save();
    }

    public static float getYawSpeed() {
        return yawSpeed;
    }

    public static void setYawSpeed(float value) {
        yawSpeed = Math.max(0f, Math.min(10f, value));
        save();
    }

    public static float getPitchSpeed() {
        return pitchSpeed;
    }

    public static void setPitchSpeed(float value) {
        pitchSpeed = Math.max(0f, Math.min(10f, value));
        save();
    }

    public static int getSpeedChangeMs() {
        return speedChangeMs;
    }

    public static void setSpeedChangeMs(int ms) {
        speedChangeMs = Math.max(0, Math.min(1000, ms));
        save();
    }

    public static int getRandomization() {
        return randomization;
    }

    public static void setRandomization(int pct) {
        randomization = Math.max(0, Math.min(100, pct));
        save();
    }

    public static boolean isYawAssist() {
        return yawAssist;
    }

    public static void setYawAssist(boolean value) {
        yawAssist = value;
        save();
    }

    public static boolean isPitchAssist() {
        return pitchAssist;
    }

    public static void setPitchAssist(boolean value) {
        pitchAssist = value;
        save();
    }

    public static int getWaitForMs() {
        return waitForMs;
    }

    public static void setWaitForMs(int ms) {
        waitForMs = Math.max(0, Math.min(1000, ms));
        save();
    }

    public static int getLerpMode() {
        return lerpMode;
    }

    public static void setLerpMode(int mode) {
        lerpMode = Math.max(0, Math.min(2, mode));
        save();
    }

    public static void cycleLerpMode() {
        setLerpMode((lerpMode + 1) % 3);
    }

    public static int getPosMode() {
        return posMode;
    }

    public static void setPosMode(int mode) {
        posMode = Math.max(0, Math.min(1, mode));
        save();
    }

    public static void cyclePosMode() {
        setPosMode((posMode + 1) % 2);
    }

    public static int getHotbarSlot() {
        return hotbarSlot;
    }

    public static void setHotbarSlot(int slot) {
        hotbarSlot = Math.max(0, Math.min(9, slot));
        save();
    }

    public static boolean isOnlyOnLeftClick() {
        return onlyOnLeftClick;
    }

    public static void setOnlyOnLeftClick(boolean value) {
        onlyOnLeftClick = value;
        save();
    }

    public static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            applyDefaults();
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8).trim();
            if (raw.isEmpty()) {
                applyDefaults();
                return;
            }
            String[] p = raw.split(";", -1);
            if (!p[0].equals(V2) || p.length < 21) {
                LOGGER.info("AA config: migrating or invalid format; using A7 defaults");
                applyDefaults();
                save();
                return;
            }
            enabled = Boolean.parseBoolean(p[1].trim());
            trackerAim = Boolean.parseBoolean(p[2].trim());
            aimAt = Integer.parseInt(p[3].trim());
            stopAtTargetVertical = Boolean.parseBoolean(p[4].trim());
            stopAtTargetHorizontal = Boolean.parseBoolean(p[5].trim());
            radius = Float.parseFloat(p[6].trim());
            seeOnly = Boolean.parseBoolean(p[7].trim());
            lookAtNearest = Boolean.parseBoolean(p[8].trim());
            fov = Float.parseFloat(p[9].trim());
            yawSpeed = Float.parseFloat(p[10].trim());
            pitchSpeed = Float.parseFloat(p[11].trim());
            speedChangeMs = Integer.parseInt(p[12].trim());
            randomization = Integer.parseInt(p[13].trim());
            yawAssist = Boolean.parseBoolean(p[14].trim());
            pitchAssist = Boolean.parseBoolean(p[15].trim());
            waitForMs = Integer.parseInt(p[16].trim());
            lerpMode = Integer.parseInt(p[17].trim());
            posMode = Integer.parseInt(p[18].trim());
            hotbarSlot = Integer.parseInt(p[19].trim());
            onlyOnLeftClick = Boolean.parseBoolean(p[20].trim());

            aimAt = Math.max(0, Math.min(2, aimAt));
            radius = Math.max(0.1f, Math.min(100f, radius));
            fov = Math.max(5f, Math.min(360f, fov));
            yawSpeed = Math.max(0f, Math.min(10f, yawSpeed));
            pitchSpeed = Math.max(0f, Math.min(10f, pitchSpeed));
            speedChangeMs = Math.max(0, Math.min(1000, speedChangeMs));
            randomization = Math.max(0, Math.min(100, randomization));
            waitForMs = Math.max(0, Math.min(1000, waitForMs));
            lerpMode = Math.max(0, Math.min(2, lerpMode));
            posMode = Math.max(0, Math.min(1, posMode));
            hotbarSlot = Math.max(0, Math.min(9, hotbarSlot));
        } catch (Exception e) {
            LOGGER.warn("Could not read AA config from {}", CONFIG_PATH, e);
            applyDefaults();
        }
    }

    public static void loadQuiet() {
        load();
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String line = V2 + ";"
                    + enabled + ";"
                    + trackerAim + ";"
                    + aimAt + ";"
                    + stopAtTargetVertical + ";"
                    + stopAtTargetHorizontal + ";"
                    + radius + ";"
                    + seeOnly + ";"
                    + lookAtNearest + ";"
                    + fov + ";"
                    + yawSpeed + ";"
                    + pitchSpeed + ";"
                    + speedChangeMs + ";"
                    + randomization + ";"
                    + yawAssist + ";"
                    + pitchAssist + ";"
                    + waitForMs + ";"
                    + lerpMode + ";"
                    + posMode + ";"
                    + hotbarSlot + ";"
                    + onlyOnLeftClick;
            Files.writeString(CONFIG_PATH, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save AA config", e);
        }
    }
}
