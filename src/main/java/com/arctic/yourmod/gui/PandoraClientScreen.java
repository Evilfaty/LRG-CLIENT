package com.arctic.yourmod.gui;

import com.arctic.yourmod.AimAssistConfig;
import com.arctic.yourmod.FreeCamConfig;
import com.arctic.yourmod.HitboxExpanderConfig;
import com.arctic.yourmod.PlayerEspConfig;
import com.arctic.yourmod.StorageEspConfig;
import com.arctic.yourmod.TriggerbotConfig;
import com.arctic.yourmod.client.TomiClientGuiStyle;
import com.arctic.yourmod.client.TomiClientSession;
import com.arctic.yourmod.key.ClientModule;
import com.arctic.yourmod.key.ModuleKeyBindsConfig;
import com.arctic.yourmod.key.OpenGuiKeyConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PandoraClientScreen extends Screen {

    private static final String VALID_USERNAME = "NODE";
    private static final String VALID_PASSWORD = "NODE";

    private static final int PANEL_W = 260;
    /** Space from bottom of tab content to footer text (fy = py + panelH - 16). */
    private static final int PANEL_FOOTER_GAP = 20;
    private static final int PANEL_MIN_H = 130;


    private static final int C_PANEL = 0xFF0D0D0D;
    private static final int C_MUTED = 0xFF6B7280;
    private static final int C_INPUT = 0xFF1A1A1A;
    private static final int C_BORDER = 0xFF252525;
    private static final int C_TAB_IDLE = 0xFF6B7280;
    private static final int C_ERROR = 0xFFFF6B6B;
    private static final int C_GRID_BORDER = 0xFF52525B;

    private static final int FIELD_W = 178;
    private static final int FIELD_H = 18;
    private static final int NAV_W = 50;
    private static final int GAP_X = 66;

    private static final int GRID_COLS = 8;
    private static final int GRID_ROWS = 4;
    private static final int GRID_CELL = 8;
    private static final int GRID_GAP = 2;

    /** Left nav: Combat sub-tabs (Modules, Visuals, Click GUI top to bottom). */
    private static final int NAV_ROW_MODULES_Y = 32;
    private static final int NAV_ROW_VISUALS_Y = 48;
    private static final int NAV_ROW_CLICKGUI_Y = 64;
    private static final int COMBAT_RIGHT_CONTENT_Y = 38;
    private static final int CLICKGUI_LABEL_GRID_GAP = 5;
    /** Vertical gap between the "Open GUI" key row and the accent label on the Click GUI tab. */
    private static final int CLICKGUI_OPEN_ROW_GAP = 6;

    private static final int LOGIN_USER_LABEL_Y = 36;
    private static final int LOGIN_USER_FIELD_Y = 46;
    private static final int LOGIN_PASS_LABEL_Y = 66;
    private static final int LOGIN_PASS_FIELD_Y = 76;
    private static final int LOGIN_ERROR_Y = 94;
    private static final int LOGIN_BUTTON_Y = 104;

    private static final int HITBOX_SLIDER_LABEL_Y = 52;
    private static final int HITBOX_SLIDER_TRACK_Y = 62;
    private static final int HITBOX_SLIDER_VALUE_Y = 72;
    private static final int HITBOX_COLOR_LABEL_Y = 82;

    private static final int HITBOX_MODULE_OUTLINE_PAD = 3;
    private static final int HITBOX_TITLE_ROW_H = 12;

    private static final int STORAGE_SLIDER_LABEL_REL = 11;
    private static final int STORAGE_SLIDER_TRACK_REL = 20;
    private static final int STORAGE_SLIDER_VALUE_REL = 28;
    private static final int STORAGE_DISTANCE_LABEL_REL = 36;
    private static final int STORAGE_DISTANCE_TRACK_REL = 45;
    private static final int STORAGE_DISTANCE_VALUE_REL = 53;
    private static final int STORAGE_DONUT_ROW_REL = 61;
    private static final int STORAGE_COLOR_LABEL_REL = 71;
    /** Player ESP: opacity + distance, then mode / line width / skeleton / tracers, then color grid. */
    private static final int PLAYER_ESP_MODE_ROW_REL = 62;
    private static final int PLAYER_ESP_LINE_WIDTH_LABEL_REL = 71;
    private static final int PLAYER_ESP_LINE_WIDTH_TRACK_REL = 80;
    private static final int PLAYER_ESP_LINE_WIDTH_VALUE_REL = 88;
    private static final int PLAYER_ESP_SKELETON_ROW_REL = 96;
    private static final int PLAYER_ESP_TRACERS_ROW_REL = 104;
    private static final int PLAYER_ESP_COLOR_LABEL_REL = 112;

    private static final int TB_TICK_LABEL_REL = 11;
    private static final int TB_TICK_TRACK_REL = 20;
    private static final int TB_TICK_VALUE_REL = 28;
    private static final int TB_SLOT_LABEL_REL = 36;
    private static final int TB_SLOT_TRACK_REL = 45;
    private static final int TB_SLOT_VALUE_REL = 53;
    private static final int TB_PREFERRED_CRIT_ROW_REL = 61;
    private static final int TB_MOUSE_SIM_ROW_REL = 69;
    private static final int TB_CLICK_SOUND_ROW_REL = 77;

    /** AA body: toggles + cycle rows, then numeric sliders. */
    private static final int AA_FIRST_ROW_REL = 11;
    private static final int AA_ROW_STEP = 10;
    private static final int AA_TOGGLE_ROWS = 8;
    private static final int AA_CYCLE_ROWS = 3;
    private static final int AA_SLIDER_BLOCK_START_REL =
            AA_FIRST_ROW_REL + (AA_TOGGLE_ROWS + AA_CYCLE_ROWS) * AA_ROW_STEP;
    private static final int AA_SLIDER_STRIDE = 22;
    private static final int AA_SLIDER_TRACK_OFFSET = 9;

    private static final int PANEL_CORNER_R = 8;
    private static final int INPUT_FIELD_CORNER_R = 5;
    private static final int MODULE_OUTLINE_CORNER_R = 5;
    private static final int SLIDER_TRACK_CORNER_R = 2;
    private static final int SLIDER_THUMB_CORNER_R = 3;
    private static final int COLOR_SWATCH_CORNER_R = 2;
    private static final int TAB_INDICATOR_CORNER_R = 1;

    private static final int[] ACCENT_PRESETS = new int[]{
            0xFFA78BFA, 0xFF818CF8, 0xFF6366F1, 0xFF3B82F6, 0xFF0EA5E9, 0xFF06B6D4, 0xFF14B8A6, 0xFF2DD4BF,
            0xFF4ADE80, 0xFF22C55E, 0xFF84CC16, 0xFFEAB308, 0xFFF59E0B, 0xFFF97316, 0xFFFB923C, 0xFFFCA5A5,
            0xFFF87171, 0xFFEF4444, 0xFFF43F5E, 0xFFEC4899, 0xFFD946EF, 0xFFC026D3, 0xFFA855F7, 0xFF9333EA,
            0xFFFFFFFF, 0xFFE5E7EB, 0xFF9CA3AF, 0xFF6B7280, 0xFF4B5563, 0xFF374151, 0xFF1F2937, 0xFF0F172A
    };

    private static final float OPEN_ANIM_SPEED = 2.8f;
    private static final float CLOSE_ANIM_SPEED = 3.2f;
    private static final float TAB_CONTENT_SPEED = 7f;
    private static final float RIGHT_PANE_FADE_SPEED = 10f;
    private static final float HITBOX_MODULE_ANIM_SPEED = 14f;

    private int panelX;
    private int panelY;
    private int panelH;

    private boolean authenticated;
    private Tab tab = Tab.LOGIN;

    private CombatSubTab combatSubTab = CombatSubTab.MODULES;
    private float combatSubTabAnim = 1f;

    /** Remember Combat sub-tab when the screen is closed and reopened. */
    private static CombatSubTab lastCombatSubTab = CombatSubTab.MODULES;

    private TextFieldWidget usernameField;
    private TextFieldWidget passwordField;
    private ButtonWidget loginButton;

    private Text authError;

    private float openAnim;
    private float tabContentAnim = 1f;

    private boolean closing;
    private float closeAnim;

    private Tab tabQueued;
    private float rightPaneAlpha = 1f;
    private boolean rightPaneFadingOut;

    private boolean hitboxSliderDragging;

    /** Right-click module header to fold; session-only (resets when GUI reopens). */
    private boolean hitboxModuleExpanded = false;
    /** 0 = fully closed, 1 = fully open; lerps toward hitboxModuleExpanded each frame. */
    private float hitboxModuleExpandAnim = 0f;

    private boolean storageEspModuleExpanded = false;
    private float storageEspModuleExpandAnim = 0f;
    private boolean storageEspOpacitySliderDragging;
    private boolean storageEspDistanceSliderDragging;

    private boolean playerEspModuleExpanded = false;
    private float playerEspModuleExpandAnim = 0f;
    private boolean playerEspOpacitySliderDragging;
    private boolean playerEspDistanceSliderDragging;
    private boolean playerEspLineWidthSliderDragging;

    private boolean aaModuleExpanded = false;
    private float aaModuleExpandAnim = 0f;

    private boolean triggerbotModuleExpanded = false;
    private float triggerbotModuleExpandAnim = 0f;
    private boolean tbDelayDragging;
    private boolean tbSlotDragging;
    private boolean aaFovSliderDragging;
    private boolean aaDistanceSliderDragging;
    private boolean aaXSpeedSliderDragging;
    private boolean aaYSpeedSliderDragging;
    private boolean aaSlotSliderDragging;
    private boolean aaSpeedChangeDragging;
    private boolean aaRandomDragging;
    private boolean aaWaitDragging;

    /** When set, next key or mouse button sets that module's toggle key. */
    private ClientModule listeningModule;
    /** When true, next key or mouse button sets the open-GUI key (not a vanilla KeyBinding). */
    private boolean capturingOpenGuiKey;

    private record HitboxTitleLayout(int titleY, int onOffX, int onOffW, int keybindX, int keybindY, int keybindW, int keybindH) {
        boolean containsOnOff(double mx, double my) {
            return mx >= onOffX && mx < onOffX + onOffW && my >= titleY && my < titleY + HITBOX_TITLE_ROW_H;
        }

        boolean containsKeybind(double mx, double my) {
            return mx >= keybindX && mx < keybindX + keybindW && my >= keybindY && my < keybindY + keybindH;
        }

        int foldRightX() {
            return keybindX - 4;
        }
    }

    private record ClickGuiOpenKeyLayout(int rowY, int keybindX, int keybindY, int keybindW, int keybindH) {
        boolean containsKeybind(double mx, double my) {
            return mx >= keybindX && mx < keybindX + keybindW && my >= keybindY && my < keybindY + keybindH;
        }
    }

    public PandoraClientScreen() {
        super(Text.empty());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Custom GUI paints its own backdrop (no vanilla dim/blur stack).
    }

    private enum Tab {
        LOGIN,
        COMBAT
    }

    private enum CombatSubTab {
        MODULES,
        VISUALS,
        CLICK_GUI
    }

    @Override
    protected void init() {
        authenticated = TomiClientSession.isLoggedIn();
        tab = authenticated ? Tab.COMBAT : Tab.LOGIN;
        tabContentAnim = 1f;
        tabQueued = null;
        rightPaneAlpha = 1f;
        rightPaneFadingOut = false;
        closing = false;
        closeAnim = 0f;
        combatSubTab = authenticated ? lastCombatSubTab : CombatSubTab.MODULES;
        combatSubTabAnim = 1f;
        hitboxModuleExpandAnim = hitboxModuleExpanded ? 1f : 0f;
        storageEspModuleExpandAnim = storageEspModuleExpanded ? 1f : 0f;
        playerEspModuleExpandAnim = playerEspModuleExpanded ? 1f : 0f;
        aaModuleExpandAnim = aaModuleExpanded ? 1f : 0f;
        triggerbotModuleExpandAnim = triggerbotModuleExpanded ? 1f : 0f;

        layoutPanelFrame();

        int cx = panelX + GAP_X;
        int yUser = panelY + LOGIN_USER_FIELD_Y;
        int yPass = panelY + LOGIN_PASS_FIELD_Y;
        int yLogin = panelY + LOGIN_BUTTON_Y;

        usernameField = new TextFieldWidget(textRenderer, cx, yUser, FIELD_W, FIELD_H, Text.translatable("yourmod.gui.username"));
        usernameField.setMaxLength(64);
        usernameField.setPlaceholder(Text.translatable("yourmod.gui.username_hint"));
        usernameField.setDrawsBackground(false);
        usernameField.setEditableColor(0xFFE8E8E8);
        usernameField.setText("");

        passwordField = new TextFieldWidget(textRenderer, cx, yPass, FIELD_W, FIELD_H, Text.translatable("yourmod.gui.password"));
        passwordField.setMaxLength(128);
        passwordField.setDrawsBackground(false);
        passwordField.setEditableColor(0xFFE8E8E8);
        passwordField.setRenderTextProvider((text, first) ->
                Text.literal("*".repeat(text.length())).asOrderedText());
        passwordField.setText("");

        loginButton = ButtonWidget.builder(Text.translatable("yourmod.gui.log_in"), b -> attemptLogin()).dimensions(cx, yLogin, FIELD_W, FIELD_H).build();

        addDrawableChild(usernameField);
        addDrawableChild(passwordField);
        addDrawableChild(loginButton);

        applyTabVisibility();
        syncLoginWidgets();
    }

    private int accentColor() {
        return TomiClientGuiStyle.getAccentArgb();
    }

    private static float easeOutCubic(float t) {
        float u = 1f - MathHelper.clamp(t, 0f, 1f);
        return 1f - u * u * u;
    }

    private static float easeInCubic(float t) {
        float u = MathHelper.clamp(t, 0f, 1f);
        return u * u * u;
    }

    private static int mulAlpha(int argb, float a) {
        int ai = (int) (255f * MathHelper.clamp(a, 0f, 1f));
        return (ai << 24) | (argb & 0xFFFFFF);
    }

    private void drawTextPlain(DrawContext context, Text text, int x, int y, int color) {
        context.drawText(textRenderer, text, x, y, color, false);
    }

    private void updateRightPaneFade(float delta) {
        if (rightPaneFadingOut) {
            rightPaneAlpha = Math.max(0f, rightPaneAlpha - delta * RIGHT_PANE_FADE_SPEED);
            if (rightPaneAlpha <= 0f) {
                tab = tabQueued;
                tabQueued = null;
                rightPaneFadingOut = false;
                tabContentAnim = 0f;
                applyTabVisibility();
            }
        } else if (rightPaneAlpha < 1f) {
            rightPaneAlpha = Math.min(1f, rightPaneAlpha + delta * RIGHT_PANE_FADE_SPEED);
        }
    }

    private void beginTabSwitch(Tab newTab) {
        if (newTab == tab && !rightPaneFadingOut) {
            return;
        }
        if (rightPaneFadingOut) {
            tabQueued = newTab;
            return;
        }
        tabQueued = newTab;
        rightPaneFadingOut = true;
    }

    private void attemptLogin() {
        authError = null;
        String u = usernameField.getText().trim();
        String p = passwordField.getText();
        if (u.isEmpty() || p.isEmpty()) {
            authError = Text.translatable("yourmod.gui.auth_empty");
            return;
        }
        if (!u.equals(VALID_USERNAME) || !p.equals(VALID_PASSWORD)) {
            authError = Text.translatable("yourmod.gui.auth_failed");
            return;
        }
        authenticated = true;
        TomiClientSession.setSession(u);
        tab = Tab.COMBAT;
        tabQueued = null;
        rightPaneFadingOut = false;
        tabContentAnim = 0f;
        rightPaneAlpha = 0f;
        combatSubTab = lastCombatSubTab;
        combatSubTabAnim = 1f;
        applyTabVisibility();
    }

    private void signOut() {
        TomiClientSession.clear();
        HitboxExpanderConfig.setEnabled(false);
        StorageEspConfig.setEnabled(false);
        PlayerEspConfig.setEnabled(false);
        TriggerbotConfig.setEnabled(false);
        AimAssistConfig.setEnabled(false);
        authError = null;
        openAnim = 0f;
        clearAndInit();
    }

    private void selectTab(Tab newTab) {
        beginTabSwitch(newTab);
    }

    private void selectCombatSubTab(CombatSubTab sub) {
        if (combatSubTab == sub) {
            return;
        }
        combatSubTab = sub;
        combatSubTabAnim = 0f;
        if (authenticated) {
            lastCombatSubTab = sub;
        }
    }

    private void applyTabVisibility() {
        boolean loginTab = tab == Tab.LOGIN;
        boolean showForm = loginTab && !authenticated;

        usernameField.setVisible(showForm);
        usernameField.setEditable(showForm);

        passwordField.setVisible(showForm);
        passwordField.setEditable(showForm);

        loginButton.visible = showForm;
        loginButton.active = showForm;
    }

    private int colorGridLeft(int cx) {
        return cx + 4;
    }

    private int clickGuiOpenRowY(int py) {
        return py + COMBAT_RIGHT_CONTENT_Y;
    }

    private int clickGuiAccentLabelY(int py) {
        return clickGuiOpenRowY(py) + HITBOX_TITLE_ROW_H + CLICKGUI_OPEN_ROW_GAP;
    }

    private int colorGridTop(int py) {
        return clickGuiAccentLabelY(py) + textRenderer.fontHeight + CLICKGUI_LABEL_GRID_GAP;
    }

    private int hitboxColorLabelY(int py) {
        return py + HITBOX_COLOR_LABEL_Y;
    }

    private int hitboxColorGridTop(int py) {
        return hitboxColorLabelY(py) + textRenderer.fontHeight + CLICKGUI_LABEL_GRID_GAP;
    }

    private int hitboxModuleGridBottom(int py) {
        int gy = hitboxColorGridTop(py);
        int stride = GRID_CELL + GRID_GAP;
        return gy + GRID_ROWS * stride - GRID_GAP;
    }

    private HitboxTitleLayout moduleTitleLayout(int cx, int titleY, boolean enabled, ClientModule module) {
        String onOff = enabled
                ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
        int onOffW = textRenderer.getWidth(onOff);
        int onOffX = cx + FIELD_W - onOffW;
        Text keyText = listeningModule == module
                ? Text.translatable("yourmod.gui.press_key")
                : module.binding().getBoundKeyLocalizedText();
        String btnStr = keyText.getString();
        if (btnStr.length() > 10) {
            btnStr = btnStr.substring(0, 10) + "\u2026";
        }
        int keybindW = Math.max(44, textRenderer.getWidth(btnStr) + 8);
        int keybindX = onOffX - 4 - keybindW;
        int keybindY = titleY - 1;
        int keybindH = 10;
        return new HitboxTitleLayout(titleY, onOffX, onOffW, keybindX, keybindY, keybindW, keybindH);
    }

    private HitboxTitleLayout hitboxTitleLayout(int cx, int py) {
        return moduleTitleLayout(cx, py + COMBAT_RIGHT_CONTENT_Y, HitboxExpanderConfig.isEnabled(), ClientModule.HITBOX_EXPANDER);
    }

    private HitboxTitleLayout storageTitleLayout(int cx, int baseY) {
        return moduleTitleLayout(cx, baseY, StorageEspConfig.isEnabled(), ClientModule.STORAGE_ESP);
    }

    private int storageColorLabelY(int baseY) {
        return baseY + STORAGE_COLOR_LABEL_REL;
    }

    private int storageColorGridTop(int baseY) {
        return storageColorLabelY(baseY) + textRenderer.fontHeight + CLICKGUI_LABEL_GRID_GAP;
    }

    private int storageModuleGridBottom(int baseY) {
        int gy = storageColorGridTop(baseY);
        int stride = GRID_CELL + GRID_GAP;
        return gy + GRID_ROWS * stride - GRID_GAP;
    }

    /**
     * Bottom Y of the storage module rounded outline (matches {@link #drawStorageModuleOutline}).
     * Must follow {@link #storageEspModuleExpandAnim} so Player ESP sits just under the card when folded.
     */
    private int visualsStorageModuleOutlineBottomY(int storageBase) {
        float e = easeOutCubic(MathHelper.clamp(storageEspModuleExpandAnim, 0f, 1f));
        int collapsedY1 = storageBase + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = storageModuleGridBottom(storageBase) + HITBOX_MODULE_OUTLINE_PAD;
        return Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
    }

    private int visualsPlayerEspBaseY(int storageBase) {
        return visualsStorageModuleOutlineBottomY(storageBase) + 3;
    }

    private HitboxTitleLayout playerEspTitleLayout(int cx, int baseY) {
        return moduleTitleLayout(cx, baseY, PlayerEspConfig.isEnabled(), ClientModule.PLAYER_ESP);
    }

    private HitboxTitleLayout freecamTitleLayout(int cx, int baseY) {
        return moduleTitleLayout(cx, baseY, FreeCamConfig.isEnabled(), ClientModule.FREECAM);
    }

    private int visualsPlayerEspModuleOutlineBottomYFromBase(int playerBase) {
        float e = easeOutCubic(MathHelper.clamp(playerEspModuleExpandAnim, 0f, 1f));
        int collapsedY1 = playerBase + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = playerEspModuleGridBottom(playerBase) + HITBOX_MODULE_OUTLINE_PAD;
        return Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
    }

    private int visualsFreeCamBaseY(int storageBase) {
        int playerBase = visualsPlayerEspBaseY(storageBase);
        return visualsPlayerEspModuleOutlineBottomYFromBase(playerBase) + 3;
    }

    private int playerEspColorLabelY(int baseY) {
        return baseY + PLAYER_ESP_COLOR_LABEL_REL;
    }

    private int playerEspColorGridTop(int baseY) {
        return playerEspColorLabelY(baseY) + textRenderer.fontHeight + CLICKGUI_LABEL_GRID_GAP;
    }

    private int playerEspModuleGridBottom(int baseY) {
        int gy = playerEspColorGridTop(baseY);
        int stride = GRID_CELL + GRID_GAP;
        return gy + GRID_ROWS * stride - GRID_GAP;
    }

    private int combatHitboxModuleOutlineBottomY(int py) {
        float e = easeOutCubic(MathHelper.clamp(hitboxModuleExpandAnim, 0f, 1f));
        int titleY = py + COMBAT_RIGHT_CONTENT_Y;
        int collapsedY1 = titleY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = hitboxModuleGridBottom(py) + HITBOX_MODULE_OUTLINE_PAD;
        return Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
    }

    private int combatAaBaseY(int py) {
        return combatHitboxModuleOutlineBottomY(py) + 3;
    }

    /**
     * Bottom Y of the AA module outline ({@link #drawAaModuleOutline}), including expand animation.
     */
    private int combatAaModuleOutlineBottomY(int py) {
        int baseY = combatAaBaseY(py);
        float e = easeOutCubic(MathHelper.clamp(aaModuleExpandAnim, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = aaModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        return Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
    }

    private int combatTriggerbotBaseY(int py) {
        return combatAaModuleOutlineBottomY(py) + 3;
    }

    private int triggerbotModuleGridBottom(int baseY) {
        return baseY + TB_CLICK_SOUND_ROW_REL + HITBOX_TITLE_ROW_H + 4;
    }

    private int combatTriggerbotModuleOutlineBottomY(int py) {
        int baseY = combatTriggerbotBaseY(py);
        float e = easeOutCubic(MathHelper.clamp(triggerbotModuleExpandAnim, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = triggerbotModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        return Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
    }

    private int clickGuiContentBottomY(int py) {
        int stride = GRID_CELL + GRID_GAP;
        int gridBottom = colorGridTop(py) + GRID_ROWS * stride - GRID_GAP;
        return gridBottom + 6;
    }

    /**
     * Bottom Y of main content for the current tab (panel-relative layout uses py = 0 for extent).
     */
    private int panelMainContentBottomForLayout() {
        if (!authenticated || tab == Tab.LOGIN) {
            return LOGIN_BUTTON_Y + FIELD_H + 2;
        }
        return switch (combatSubTab) {
            case MODULES -> combatTriggerbotModuleOutlineBottomY(0);
            case VISUALS -> visualsFreeCamModuleOutlineBottomY(0);
            case CLICK_GUI -> clickGuiContentBottomY(0);
        };
    }

    private int visualsFreeCamModuleOutlineBottomY(int py) {
        int storageBase = py + COMBAT_RIGHT_CONTENT_Y;
        int freecamBase = visualsFreeCamBaseY(storageBase);
        // FreeCam card is non-expandable (title only).
        return freecamBase + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
    }

    private void layoutPanelFrame() {
        panelX = (width - PANEL_W) / 2;
        int rawH = panelMainContentBottomForLayout() + PANEL_FOOTER_GAP;
        int maxH = Math.max(height - 8, PANEL_MIN_H);
        panelH = Math.min(Math.max(rawH, PANEL_MIN_H), maxH);
        panelY = (height - panelH) / 2;
    }

    private void syncLoginWidgets() {
        int cx = panelX + GAP_X;
        usernameField.setX(cx);
        usernameField.setY(panelY + LOGIN_USER_FIELD_Y);
        passwordField.setX(cx);
        passwordField.setY(panelY + LOGIN_PASS_FIELD_Y);
        loginButton.setX(cx);
        loginButton.setY(panelY + LOGIN_BUTTON_Y);
    }

    private HitboxTitleLayout triggerbotTitleLayout(int cx, int baseY) {
        return moduleTitleLayout(cx, baseY, TriggerbotConfig.isEnabled(), ClientModule.TRIGGERBOT);
    }

    private int aaModuleGridBottom(int baseY) {
        int lastLabelRel = AA_SLIDER_BLOCK_START_REL + 7 * AA_SLIDER_STRIDE;
        int lastTrackRel = lastLabelRel + AA_SLIDER_TRACK_OFFSET;
        return baseY + lastTrackRel + 4 + 10;
    }

    private static int aaRowY(int baseY, int rowIndex) {
        return baseY + AA_FIRST_ROW_REL + rowIndex * AA_ROW_STEP;
    }

    private static int aaSliderLabelRel(int sliderIndex) {
        return AA_SLIDER_BLOCK_START_REL + sliderIndex * AA_SLIDER_STRIDE;
    }

    private static int aaSliderTrackRel(int sliderIndex) {
        return aaSliderLabelRel(sliderIndex) + AA_SLIDER_TRACK_OFFSET;
    }

    private void drawAaToggleRow(
            DrawContext context,
            int cx,
            int aaBase,
            float aaBodyA,
            int accent,
            int rowIndex,
            String label,
            boolean on,
            String onStr,
            String offStr
    ) {
        int y = aaRowY(aaBase, rowIndex);
        String rhs = on ? onStr : offStr;
        drawTextPlain(context, Text.literal(label), cx, y, mulAlpha(C_MUTED, aaBodyA));
        drawTextPlain(
                context,
                Text.literal(rhs),
                cx + FIELD_W - textRenderer.getWidth(rhs),
                y,
                mulAlpha(on ? accent : C_MUTED, aaBodyA)
        );
    }

    private void drawAaCycleRow(
            DrawContext context,
            int cx,
            int aaBase,
            float aaBodyA,
            int rowIndex,
            String label,
            String value
    ) {
        int y = aaRowY(aaBase, rowIndex);
        drawTextPlain(context, Text.literal(label), cx, y, mulAlpha(C_MUTED, aaBodyA));
        drawTextPlain(
                context,
                Text.literal(value),
                cx + FIELD_W - textRenderer.getWidth(value),
                y,
                mulAlpha(C_MUTED, aaBodyA)
        );
    }

    private void drawAaSlider(
            DrawContext context,
            int cx,
            int aaBase,
            float aaBodyA,
            int accent,
            int sliderIndex,
            String label,
            float t
    ) {
        t = MathHelper.clamp(t, 0f, 1f);
        int ly = aaBase + aaSliderLabelRel(sliderIndex);
        int trackY = aaBase + aaSliderTrackRel(sliderIndex);
        drawTextPlain(context, Text.literal(label), cx, ly, mulAlpha(C_MUTED, aaBodyA));
        GuiRounded.fillRoundedRect(
                context,
                cx,
                trackY,
                FIELD_W,
                4,
                SLIDER_TRACK_CORNER_R,
                mulAlpha(C_INPUT, aaBodyA)
        );
        int thumbX = cx + (int) (t * (FIELD_W - 8));
        GuiRounded.fillRoundedRect(
                context,
                thumbX,
                trackY - 2,
                8,
                8,
                SLIDER_THUMB_CORNER_R,
                mulAlpha(accent, aaBodyA)
        );
    }

    private HitboxTitleLayout aaTitleLayout(int cx, int baseY) {
        return moduleTitleLayout(cx, baseY, AimAssistConfig.isEnabled(), ClientModule.AA);
    }

    private void drawAaModuleOutline(
            DrawContext context,
            int cx,
            int baseY,
            float borderAlpha,
            float expandT,
            int panelInnerArgb,
            boolean moduleEnabled,
            int accentArgb
    ) {
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = baseY - HITBOX_MODULE_OUTLINE_PAD;
        float e = easeOutCubic(MathHelper.clamp(expandT, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = aaModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        int y1 = Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    private void drawTriggerbotModuleOutline(
            DrawContext context,
            int cx,
            int baseY,
            float borderAlpha,
            float expandT,
            int panelInnerArgb,
            boolean moduleEnabled,
            int accentArgb
    ) {
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = baseY - HITBOX_MODULE_OUTLINE_PAD;
        float e = easeOutCubic(MathHelper.clamp(expandT, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = triggerbotModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        int y1 = Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    public boolean isCapturingModuleKey() {
        return listeningModule != null || capturingOpenGuiKey;
    }

    private ClickGuiOpenKeyLayout clickGuiOpenKeyLayout(int cx, int py) {
        int rowY = clickGuiOpenRowY(py);
        Text keyText = capturingOpenGuiKey
                ? Text.translatable("yourmod.gui.press_key")
                : OpenGuiKeyConfig.getKey().getLocalizedText();
        String btnStr = keyText.getString();
        if (btnStr.length() > 10) {
            btnStr = btnStr.substring(0, 10) + "\u2026";
        }
        int keybindW = Math.max(44, textRenderer.getWidth(btnStr) + 8);
        int keybindX = cx + FIELD_W - keybindW;
        int keybindY = rowY - 2;
        int keybindH = 12;
        return new ClickGuiOpenKeyLayout(rowY, keybindX, keybindY, keybindW, keybindH);
    }

    private static int moduleOutlineBorderArgb(float borderAlpha, boolean moduleEnabled, int accentArgb) {
        return mulAlpha(moduleEnabled ? accentArgb : C_GRID_BORDER, borderAlpha);
    }

    private void drawHitboxModuleOutline(DrawContext context, int cx, int py, float borderAlpha, float expandT, int panelInnerArgb, boolean moduleEnabled, int accentArgb) {
        int titleY = py + COMBAT_RIGHT_CONTENT_Y;
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = titleY - HITBOX_MODULE_OUTLINE_PAD;
        float e = easeOutCubic(MathHelper.clamp(expandT, 0f, 1f));
        int collapsedY1 = titleY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = hitboxModuleGridBottom(py) + HITBOX_MODULE_OUTLINE_PAD;
        int y1 = Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    private void drawStorageModuleOutline(DrawContext context, int cx, int baseY, float borderAlpha, float expandT, int panelInnerArgb, boolean moduleEnabled, int accentArgb) {
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = baseY - HITBOX_MODULE_OUTLINE_PAD;
        float e = easeOutCubic(MathHelper.clamp(expandT, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = storageModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        int y1 = Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    private void drawPlayerEspModuleOutline(DrawContext context, int cx, int baseY, float borderAlpha, float expandT, int panelInnerArgb, boolean moduleEnabled, int accentArgb) {
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = baseY - HITBOX_MODULE_OUTLINE_PAD;
        float e = easeOutCubic(MathHelper.clamp(expandT, 0f, 1f));
        int collapsedY1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD;
        int expandedY1 = playerEspModuleGridBottom(baseY) + HITBOX_MODULE_OUTLINE_PAD;
        int y1 = Math.round(collapsedY1 + (expandedY1 - collapsedY1) * e);
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    private void drawFreeCamModuleOutline(DrawContext context, int cx, int baseY, float borderAlpha, int panelInnerArgb, boolean moduleEnabled, int accentArgb) {
        int x0 = cx - HITBOX_MODULE_OUTLINE_PAD;
        int x1 = cx + FIELD_W + HITBOX_MODULE_OUTLINE_PAD;
        int y0 = baseY - HITBOX_MODULE_OUTLINE_PAD;
        int y1 = baseY + HITBOX_TITLE_ROW_H + HITBOX_MODULE_OUTLINE_PAD; // title only (no expandable body)
        int w = x1 - x0;
        int h = y1 - y0;
        int border = moduleOutlineBorderArgb(borderAlpha, moduleEnabled, accentArgb);
        int rr = Math.min(MODULE_OUTLINE_CORNER_R, Math.max(2, Math.min(w / 2, h / 2)));
        GuiRounded.fillRoundedBorder(context, x0, y0, w, h, rr, border, panelInnerArgb);
    }

    private static float expandFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return (float) Math.max(0, Math.min(5, t * 5.0));
    }

    private static int alphaFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(1, Math.min(255, (int) Math.round(t * 255.0)));
    }

    private static int distanceFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(8, Math.min(256, (int) Math.round(8 + t * (256 - 8))));
    }

    private static int lineWidthFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(1, Math.min(12, (int) Math.round(1 + t * 11)));
    }

    private static int triggerDelayTicksFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(0, Math.min(20, (int) Math.round(t * 20.0)));
    }

    private static int hotbarSlotFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(1, Math.min(9, (int) Math.round(1 + t * 8)));
    }

    private static float fovFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return (float) Math.max(5f, Math.min(360f, 5f + t * (360f - 5f)));
    }

    private static float aaRadiusFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return (float) Math.max(0.1f, Math.min(100f, 0.1f + t * (100f - 0.1f)));
    }

    private static float aaSpeedFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return (float) Math.max(0f, Math.min(10f, t * 10.0));
    }

    private static int aaMsFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(0, Math.min(1000, (int) Math.round(t * 1000.0)));
    }

    private static int aaRandomFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        return Math.max(0, Math.min(100, (int) Math.round(t * 100.0)));
    }

    private static int slotFromSliderMouse(double mouseX, int cx) {
        double t = (mouseX - cx) / (double) FIELD_W;
        t = MathHelper.clamp((float) t, 0f, 1f);
        // 0..9 (0 = Any, 1..9 = hotbar slots)
        return (int) Math.round(t * 9d);
    }

    private boolean isOverHitboxSlider(double mouseX, double mouseY, int cx, int trackY) {
        int padY = 3;
        return mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= trackY - padY && mouseY < trackY + 4 + padY;
    }

    private boolean handleModulesTabClick(double mouseX, double mouseY, float paneA, int cx, int py) {
        float subA = paneA * easeOutCubic(combatSubTabAnim);
        if (subA < 0.05f) {
            return false;
        }
        if (handleHitboxModuleClick(mouseX, mouseY, cx, py)) {
            return true;
        }
        if (handleAaModuleClick(mouseX, mouseY, cx, combatAaBaseY(py))) {
            return true;
        }
        return handleTriggerbotModuleClick(mouseX, mouseY, cx, combatTriggerbotBaseY(py));
    }

    private boolean handleVisualsTabClick(double mouseX, double mouseY, float paneA, int cx, int py) {
        float subA = paneA * easeOutCubic(combatSubTabAnim);
        if (subA < 0.05f) {
            return false;
        }
        int storageBase = py + COMBAT_RIGHT_CONTENT_Y;
        if (handleStorageEspModulesClick(mouseX, mouseY, cx, storageBase)) {
            return true;
        }
        int playerBase = visualsPlayerEspBaseY(storageBase);
        if (handlePlayerEspModulesClick(mouseX, mouseY, cx, playerBase)) {
            return true;
        }
        return handleFreeCamModulesClick(mouseX, mouseY, cx, visualsFreeCamBaseY(storageBase));
    }

    private boolean handleHitboxModuleClick(double mouseX, double mouseY, int cx, int py) {
        HitboxTitleLayout hitboxTitle = hitboxTitleLayout(cx, py);
        if (hitboxTitle.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.HITBOX_EXPANDER) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.HITBOX_EXPANDER;
            }
            return true;
        }
        if (hitboxTitle.containsOnOff(mouseX, mouseY)) {
            HitboxExpanderConfig.setEnabled(!HitboxExpanderConfig.isEnabled());
            return true;
        }
        if (!hitboxModuleExpanded || hitboxModuleExpandAnim < 0.2f) {
            return false;
        }
        int trackY = py + HITBOX_SLIDER_TRACK_Y;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackY)) {
            hitboxSliderDragging = true;
            HitboxExpanderConfig.setExpandBlocks(expandFromSliderMouse(mouseX, cx));
            return true;
        }
        int gx = colorGridLeft(cx);
        int gy = hitboxColorGridTop(py);
        int stride = GRID_CELL + GRID_GAP;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = row * GRID_COLS + col;
                if (idx >= ACCENT_PRESETS.length) {
                    break;
                }
                int x0 = gx + col * stride;
                int y0 = gy + row * stride;
                if (mouseX >= x0 && mouseX < x0 + GRID_CELL && mouseY >= y0 && mouseY < y0 + GRID_CELL) {
                    HitboxExpanderConfig.setHitboxColorArgb(ACCENT_PRESETS[idx]);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean handleAaModuleClick(double mouseX, double mouseY, int cx, int baseY) {
        HitboxTitleLayout t = aaTitleLayout(cx, baseY);
        if (t.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.AA) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.AA;
            }
            return true;
        }
        if (t.containsOnOff(mouseX, mouseY)) {
            AimAssistConfig.setEnabled(!AimAssistConfig.isEnabled());
            return true;
        }

        // UX: left-click chevron expands/collapses the AA card.
        float aaExpandEase = easeOutCubic(MathHelper.clamp(aaModuleExpandAnim, 0f, 1f));
        String aaChevron = aaExpandEase > 0.5f ? "\u25BE" : "\u25B8";
        int aaChevronW = textRenderer.getWidth(aaChevron);
        if (mouseX >= cx && mouseX < cx + aaChevronW
                && mouseY >= baseY && mouseY < baseY + HITBOX_TITLE_ROW_H) {
            aaModuleExpanded = !aaModuleExpanded;
            return true;
        }

        if (!aaModuleExpanded || aaModuleExpandAnim < 0.2f) {
            return false;
        }

        int rowH = AA_ROW_STEP;
        // 0 Tracker, 1 Stop vert, 2 Stop horiz, 3 See, 4 Nearest, 5 Horiz assist, 6 Vert assist, 7 Left click only
        if (inAaRow(mouseX, mouseY, cx, baseY, 0, rowH)) {
            AimAssistConfig.setTrackerAim(!AimAssistConfig.isTrackerAim());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 1, rowH)) {
            AimAssistConfig.setStopAtTargetVertical(!AimAssistConfig.isStopAtTargetVertical());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 2, rowH)) {
            AimAssistConfig.setStopAtTargetHorizontal(!AimAssistConfig.isStopAtTargetHorizontal());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 3, rowH)) {
            AimAssistConfig.setSeeOnly(!AimAssistConfig.isSeeOnly());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 4, rowH)) {
            AimAssistConfig.setLookAtNearest(!AimAssistConfig.isLookAtNearest());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 5, rowH)) {
            AimAssistConfig.setYawAssist(!AimAssistConfig.isYawAssist());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 6, rowH)) {
            AimAssistConfig.setPitchAssist(!AimAssistConfig.isPitchAssist());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 7, rowH)) {
            AimAssistConfig.setOnlyOnLeftClick(!AimAssistConfig.isOnlyOnLeftClick());
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 8, rowH)) {
            AimAssistConfig.cycleAimAt();
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 9, rowH)) {
            AimAssistConfig.cycleLerpMode();
            return true;
        }
        if (inAaRow(mouseX, mouseY, cx, baseY, 10, rowH)) {
            AimAssistConfig.cyclePosMode();
            return true;
        }

        int fovTrackY = baseY + aaSliderTrackRel(1);
        if (isOverHitboxSlider(mouseX, mouseY, cx, fovTrackY)) {
            aaFovSliderDragging = true;
            AimAssistConfig.setFov(fovFromSliderMouse(mouseX, cx));
            return true;
        }
        int distTrackY = baseY + aaSliderTrackRel(0);
        if (isOverHitboxSlider(mouseX, mouseY, cx, distTrackY)) {
            aaDistanceSliderDragging = true;
            AimAssistConfig.setRadius(aaRadiusFromSliderMouse(mouseX, cx));
            return true;
        }
        int xTrackY = baseY + aaSliderTrackRel(2);
        if (isOverHitboxSlider(mouseX, mouseY, cx, xTrackY)) {
            aaXSpeedSliderDragging = true;
            AimAssistConfig.setYawSpeed(aaSpeedFromSliderMouse(mouseX, cx));
            return true;
        }
        int yTrackY = baseY + aaSliderTrackRel(3);
        if (isOverHitboxSlider(mouseX, mouseY, cx, yTrackY)) {
            aaYSpeedSliderDragging = true;
            AimAssistConfig.setPitchSpeed(aaSpeedFromSliderMouse(mouseX, cx));
            return true;
        }
        int spdTrackY = baseY + aaSliderTrackRel(4);
        if (isOverHitboxSlider(mouseX, mouseY, cx, spdTrackY)) {
            aaSpeedChangeDragging = true;
            AimAssistConfig.setSpeedChangeMs(aaMsFromSliderMouse(mouseX, cx));
            return true;
        }
        int rndTrackY = baseY + aaSliderTrackRel(5);
        if (isOverHitboxSlider(mouseX, mouseY, cx, rndTrackY)) {
            aaRandomDragging = true;
            AimAssistConfig.setRandomization(aaRandomFromSliderMouse(mouseX, cx));
            return true;
        }
        int waitTrackY = baseY + aaSliderTrackRel(6);
        if (isOverHitboxSlider(mouseX, mouseY, cx, waitTrackY)) {
            aaWaitDragging = true;
            AimAssistConfig.setWaitForMs(aaMsFromSliderMouse(mouseX, cx));
            return true;
        }
        int slotTrackY = baseY + aaSliderTrackRel(7);
        if (isOverHitboxSlider(mouseX, mouseY, cx, slotTrackY)) {
            aaSlotSliderDragging = true;
            AimAssistConfig.setHotbarSlot(slotFromSliderMouse(mouseX, cx));
            return true;
        }

        return false;
    }

    private boolean handleTriggerbotModuleClick(double mouseX, double mouseY, int cx, int baseY) {
        HitboxTitleLayout t = triggerbotTitleLayout(cx, baseY);
        if (t.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.TRIGGERBOT) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.TRIGGERBOT;
            }
            return true;
        }
        if (t.containsOnOff(mouseX, mouseY)) {
            TriggerbotConfig.setEnabled(!TriggerbotConfig.isEnabled());
            return true;
        }
        float tbExpandEase = easeOutCubic(MathHelper.clamp(triggerbotModuleExpandAnim, 0f, 1f));
        String tbChevron = tbExpandEase > 0.5f ? "\u25BE" : "\u25B8";
        int tbChevronW = textRenderer.getWidth(tbChevron);
        if (mouseX >= cx && mouseX < cx + tbChevronW
                && mouseY >= baseY && mouseY < baseY + HITBOX_TITLE_ROW_H) {
            triggerbotModuleExpanded = !triggerbotModuleExpanded;
            return true;
        }
        if (!triggerbotModuleExpanded || triggerbotModuleExpandAnim < 0.2f) {
            return false;
        }
        int trackDelay = baseY + TB_TICK_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackDelay)) {
            tbDelayDragging = true;
            TriggerbotConfig.setDelayTicks(triggerDelayTicksFromSliderMouse(mouseX, cx));
            return true;
        }
        int trackSlot = baseY + TB_SLOT_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackSlot)) {
            tbSlotDragging = true;
            TriggerbotConfig.setHotbarSlot(hotbarSlotFromSliderMouse(mouseX, cx));
            return true;
        }
        int prefY = baseY + TB_PREFERRED_CRIT_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= prefY && mouseY < prefY + HITBOX_TITLE_ROW_H) {
            TriggerbotConfig.setPreferredCrits(!TriggerbotConfig.isPreferredCrits());
            return true;
        }
        int simY = baseY + TB_MOUSE_SIM_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= simY && mouseY < simY + HITBOX_TITLE_ROW_H) {
            TriggerbotConfig.setMouseSimulation(!TriggerbotConfig.isMouseSimulation());
            return true;
        }
        int sndY = baseY + TB_CLICK_SOUND_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= sndY && mouseY < sndY + HITBOX_TITLE_ROW_H) {
            TriggerbotConfig.setClickSound(!TriggerbotConfig.isClickSound());
            return true;
        }
        return false;
    }

    private boolean inAaRow(double mouseX, double mouseY, int cx, int baseY, int rowIndex, int rowH) {
        int y = aaRowY(baseY, rowIndex);
        return mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= y && mouseY < y + rowH;
    }

    private boolean handleStorageEspModulesClick(double mouseX, double mouseY, int cx, int storageBase) {
        HitboxTitleLayout st = storageTitleLayout(cx, storageBase);
        if (st.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.STORAGE_ESP) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.STORAGE_ESP;
            }
            return true;
        }
        if (st.containsOnOff(mouseX, mouseY)) {
            StorageEspConfig.setEnabled(!StorageEspConfig.isEnabled());
            return true;
        }
        if (!storageEspModuleExpanded || storageEspModuleExpandAnim < 0.2f) {
            return false;
        }
        int trackOpacityY = storageBase + STORAGE_SLIDER_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackOpacityY)) {
            storageEspOpacitySliderDragging = true;
            StorageEspConfig.setAlpha(alphaFromSliderMouse(mouseX, cx));
            return true;
        }
        int trackDistanceY = storageBase + STORAGE_DISTANCE_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackDistanceY)) {
            storageEspDistanceSliderDragging = true;
            StorageEspConfig.setMaxDistanceBlocks(distanceFromSliderMouse(mouseX, cx));
            return true;
        }
        int donutY = storageBase + STORAGE_DONUT_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= donutY && mouseY < donutY + HITBOX_TITLE_ROW_H) {
            StorageEspConfig.setDonutBypass(!StorageEspConfig.isDonutBypass());
            return true;
        }
        int gx = colorGridLeft(cx);
        int gy = storageColorGridTop(storageBase);
        int stride = GRID_CELL + GRID_GAP;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = row * GRID_COLS + col;
                if (idx >= ACCENT_PRESETS.length) {
                    break;
                }
                int x0 = gx + col * stride;
                int y0 = gy + row * stride;
                if (mouseX >= x0 && mouseX < x0 + GRID_CELL && mouseY >= y0 && mouseY < y0 + GRID_CELL) {
                    StorageEspConfig.setBoxColorArgb(ACCENT_PRESETS[idx]);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean handlePlayerEspModulesClick(double mouseX, double mouseY, int cx, int playerBase) {
        HitboxTitleLayout pt = playerEspTitleLayout(cx, playerBase);
        if (pt.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.PLAYER_ESP) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.PLAYER_ESP;
            }
            return true;
        }
        if (pt.containsOnOff(mouseX, mouseY)) {
            PlayerEspConfig.setEnabled(!PlayerEspConfig.isEnabled());
            return true;
        }
        if (!playerEspModuleExpanded || playerEspModuleExpandAnim < 0.2f) {
            return false;
        }
        int trackOpacityY = playerBase + STORAGE_SLIDER_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackOpacityY)) {
            playerEspOpacitySliderDragging = true;
            PlayerEspConfig.setAlpha(alphaFromSliderMouse(mouseX, cx));
            return true;
        }
        int trackDistanceY = playerBase + STORAGE_DISTANCE_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackDistanceY)) {
            playerEspDistanceSliderDragging = true;
            PlayerEspConfig.setMaxDistanceBlocks(distanceFromSliderMouse(mouseX, cx));
            return true;
        }
        int modeY = playerBase + PLAYER_ESP_MODE_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= modeY && mouseY < modeY + HITBOX_TITLE_ROW_H) {
            PlayerEspConfig.cycleMode();
            return true;
        }
        int trackLineWY = playerBase + PLAYER_ESP_LINE_WIDTH_TRACK_REL;
        if (isOverHitboxSlider(mouseX, mouseY, cx, trackLineWY)) {
            playerEspLineWidthSliderDragging = true;
            PlayerEspConfig.setLineWidth(lineWidthFromSliderMouse(mouseX, cx));
            return true;
        }
        int skeletonY = playerBase + PLAYER_ESP_SKELETON_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= skeletonY && mouseY < skeletonY + HITBOX_TITLE_ROW_H) {
            PlayerEspConfig.setSkeletonEnabled(!PlayerEspConfig.isSkeletonEnabled());
            return true;
        }
        int tracersY = playerBase + PLAYER_ESP_TRACERS_ROW_REL;
        if (mouseX >= cx && mouseX < cx + FIELD_W && mouseY >= tracersY && mouseY < tracersY + HITBOX_TITLE_ROW_H) {
            PlayerEspConfig.setTracers(!PlayerEspConfig.isTracers());
            return true;
        }
        int gx = colorGridLeft(cx);
        int gy = playerEspColorGridTop(playerBase);
        int stride = GRID_CELL + GRID_GAP;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = row * GRID_COLS + col;
                if (idx >= ACCENT_PRESETS.length) {
                    break;
                }
                int x0 = gx + col * stride;
                int y0 = gy + row * stride;
                if (mouseX >= x0 && mouseX < x0 + GRID_CELL && mouseY >= y0 && mouseY < y0 + GRID_CELL) {
                    PlayerEspConfig.setBoxColorArgb(ACCENT_PRESETS[idx]);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean handleFreeCamModulesClick(double mouseX, double mouseY, int cx, int freecamBase) {
        HitboxTitleLayout fc = freecamTitleLayout(cx, freecamBase);
        if (fc.containsKeybind(mouseX, mouseY)) {
            if (listeningModule == ClientModule.FREECAM) {
                listeningModule = null;
            } else {
                listeningModule = ClientModule.FREECAM;
            }
            return true;
        }
        if (fc.containsOnOff(mouseX, mouseY)) {
            FreeCamConfig.setEnabled(!FreeCamConfig.isEnabled());
            return true;
        }
        return false;
    }

    private boolean handleCombatSubTabRightClick(double mouseX, double mouseY, float paneA, int cx, int py) {
        float subA = paneA * easeOutCubic(combatSubTabAnim);
        if (subA < 0.05f) {
            return false;
        }
        if (combatSubTab == CombatSubTab.MODULES) {
            HitboxTitleLayout hitboxTitle = hitboxTitleLayout(cx, py);
            if (mouseX >= cx && mouseX < hitboxTitle.foldRightX()
                    && mouseY >= hitboxTitle.titleY() && mouseY < hitboxTitle.titleY() + HITBOX_TITLE_ROW_H) {
                hitboxModuleExpanded = !hitboxModuleExpanded;
                return true;
            }
            HitboxTitleLayout aaTitle = aaTitleLayout(cx, combatAaBaseY(py));
            if (mouseX >= cx && mouseX < aaTitle.foldRightX()
                    && mouseY >= aaTitle.titleY() && mouseY < aaTitle.titleY() + HITBOX_TITLE_ROW_H) {
                aaModuleExpanded = !aaModuleExpanded;
                return true;
            }
            HitboxTitleLayout triggerTitle = triggerbotTitleLayout(cx, combatTriggerbotBaseY(py));
            if (mouseX >= cx && mouseX < triggerTitle.foldRightX()
                    && mouseY >= triggerTitle.titleY() && mouseY < triggerTitle.titleY() + HITBOX_TITLE_ROW_H) {
                triggerbotModuleExpanded = !triggerbotModuleExpanded;
                return true;
            }
            return false;
        }
        if (combatSubTab == CombatSubTab.VISUALS) {
            int storageBase = py + COMBAT_RIGHT_CONTENT_Y;
            HitboxTitleLayout st = storageTitleLayout(cx, storageBase);
            if (mouseX >= cx && mouseX < st.foldRightX()
                    && mouseY >= st.titleY() && mouseY < st.titleY() + HITBOX_TITLE_ROW_H) {
                storageEspModuleExpanded = !storageEspModuleExpanded;
                return true;
            }
            int playerBase = visualsPlayerEspBaseY(storageBase);
            HitboxTitleLayout pt = playerEspTitleLayout(cx, playerBase);
            if (mouseX >= cx && mouseX < pt.foldRightX()
                    && mouseY >= pt.titleY() && mouseY < pt.titleY() + HITBOX_TITLE_ROW_H) {
                playerEspModuleExpanded = !playerEspModuleExpanded;
                return true;
            }

            // AA is also rendered in MODULES/Visuals content area depending on layout state,
            // so allow folding it here too (safe no-op when not visible).
            HitboxTitleLayout aaTitle = aaTitleLayout(cx, combatAaBaseY(py));
            if (mouseX >= cx && mouseX < aaTitle.foldRightX()
                    && mouseY >= aaTitle.titleY() && mouseY < aaTitle.titleY() + HITBOX_TITLE_ROW_H) {
                aaModuleExpanded = !aaModuleExpanded;
                return true;
            }
        }
        return false;
    }

    private boolean handleCombatContentClick(double mouseX, double mouseY, float paneA) {
        if (paneA < 0.05f || tab != Tab.COMBAT) {
            return false;
        }
        int py = panelY;
        int cx = panelX + GAP_X;
        if (combatSubTab == CombatSubTab.MODULES) {
            return handleModulesTabClick(mouseX, mouseY, paneA, cx, py);
        }
        if (combatSubTab == CombatSubTab.VISUALS) {
            return handleVisualsTabClick(mouseX, mouseY, paneA, cx, py);
        }
        if (combatSubTab != CombatSubTab.CLICK_GUI) {
            return false;
        }
        float subA = paneA * easeOutCubic(combatSubTabAnim);
        if (subA < 0.05f) {
            return false;
        }
        ClickGuiOpenKeyLayout openKey = clickGuiOpenKeyLayout(cx, py);
        if (openKey.containsKeybind(mouseX, mouseY)) {
            if (capturingOpenGuiKey) {
                capturingOpenGuiKey = false;
            } else {
                capturingOpenGuiKey = true;
            }
            return true;
        }
        int gx = colorGridLeft(cx);
        int gy = colorGridTop(py);
        int stride = GRID_CELL + GRID_GAP;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = row * GRID_COLS + col;
                if (idx >= ACCENT_PRESETS.length) {
                    break;
                }
                int x0 = gx + col * stride;
                int y0 = gy + row * stride;
                if (mouseX >= x0 && mouseX < x0 + GRID_CELL && mouseY >= y0 && mouseY < y0 + GRID_CELL) {
                    TomiClientGuiStyle.setAccentArgb(ACCENT_PRESETS[idx]);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        closeAnim = 0f;
    }

    private void finishClose() {
        if (authenticated) {
            lastCombatSubTab = combatSubTab;
        }
        closing = false;
        super.close();
    }

    private boolean isMouseOverSignOut(double mouseX, double mouseY) {
        if (!authenticated) {
            return false;
        }
        Text label = Text.translatable("yourmod.gui.sign_out");
        int tw = textRenderer.getWidth(label);
        int sx = panelX + PANEL_W - tw - 10;
        int sy = panelY + panelH - 14;
        int padX = 3;
        int padY = 2;
        return mouseX >= sx - padX && mouseX < sx + tw + padX && mouseY >= sy - padY && mouseY < sy + textRenderer.fontHeight + padY;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (capturingOpenGuiKey) {
            if (isMouseOverSignOut(mouseX, mouseY)) {
                capturingOpenGuiKey = false;
                return true;
            }
            if (authenticated && tab == Tab.COMBAT && combatSubTab == CombatSubTab.CLICK_GUI) {
                int cx = panelX + GAP_X;
                ClickGuiOpenKeyLayout openKey = clickGuiOpenKeyLayout(cx, panelY);
                if (openKey.containsKeybind(mouseX, mouseY)) {
                    capturingOpenGuiKey = false;
                    return true;
                }
            }
            if (mouseX >= panelX && mouseX < panelX + PANEL_W && mouseY >= panelY && mouseY < panelY + panelH) {
                InputUtil.Key key = InputUtil.Type.MOUSE.createFromCode(button);
                OpenGuiKeyConfig.setKey(key);
                capturingOpenGuiKey = false;
                return true;
            }
            capturingOpenGuiKey = false;
            return true;
        }
        if (listeningModule != null) {
            if (isMouseOverSignOut(mouseX, mouseY)) {
                listeningModule = null;
                return true;
            }
            if (authenticated && tab == Tab.COMBAT) {
                int cx = panelX + GAP_X;
                int py = panelY;
                if (listeningModule == ClientModule.HITBOX_EXPANDER && combatSubTab == CombatSubTab.MODULES) {
                    HitboxTitleLayout hitboxTitle = hitboxTitleLayout(cx, py);
                    if (hitboxTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                } else if (listeningModule == ClientModule.STORAGE_ESP && combatSubTab == CombatSubTab.VISUALS) {
                    HitboxTitleLayout storageTitle = storageTitleLayout(cx, py + COMBAT_RIGHT_CONTENT_Y);
                    if (storageTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                } else if (listeningModule == ClientModule.PLAYER_ESP && combatSubTab == CombatSubTab.VISUALS) {
                    HitboxTitleLayout playerTitle = playerEspTitleLayout(cx, visualsPlayerEspBaseY(py + COMBAT_RIGHT_CONTENT_Y));
                    if (playerTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                } else if (listeningModule == ClientModule.FREECAM && combatSubTab == CombatSubTab.VISUALS) {
                    HitboxTitleLayout freecamTitle = freecamTitleLayout(cx, visualsFreeCamBaseY(py + COMBAT_RIGHT_CONTENT_Y));
                    if (freecamTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                } else if (listeningModule == ClientModule.AA && combatSubTab == CombatSubTab.MODULES) {
                    HitboxTitleLayout aaTitle = aaTitleLayout(cx, combatAaBaseY(py));
                    if (aaTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                } else if (listeningModule == ClientModule.TRIGGERBOT && combatSubTab == CombatSubTab.MODULES) {
                    HitboxTitleLayout triggerTitle = triggerbotTitleLayout(cx, combatTriggerbotBaseY(py));
                    if (triggerTitle.containsKeybind(mouseX, mouseY)) {
                        listeningModule = null;
                        return true;
                    }
                }
            }
            if (mouseX >= panelX && mouseX < panelX + PANEL_W && mouseY >= panelY && mouseY < panelY + panelH) {
                InputUtil.Key key = InputUtil.Type.MOUSE.createFromCode(button);
                ModuleKeyBindsConfig.saveBinding(listeningModule, key);
                listeningModule = null;
                return true;
            }
            listeningModule = null;
            return true;
        }
        if (button == 0) {
            if (isMouseOverSignOut(mouseX, mouseY)) {
                signOut();
                return true;
            }
            int lx = panelX + 8;
            int navHitW = NAV_W + 8;
            if (!authenticated) {
                int tabLoginY = panelY + NAV_ROW_MODULES_Y;
                if (mouseX >= lx && mouseX < lx + navHitW && mouseY >= tabLoginY && mouseY < tabLoginY + 16) {
                    selectTab(Tab.LOGIN);
                    return true;
                }
            } else {
                int modulesNavY = panelY + NAV_ROW_MODULES_Y;
                if (mouseX >= lx && mouseX < lx + navHitW && mouseY >= modulesNavY && mouseY < modulesNavY + 16) {
                    selectCombatSubTab(CombatSubTab.MODULES);
                    return true;
                }
                int visualsNavY = panelY + NAV_ROW_VISUALS_Y;
                if (mouseX >= lx && mouseX < lx + navHitW && mouseY >= visualsNavY && mouseY < visualsNavY + 16) {
                    selectCombatSubTab(CombatSubTab.VISUALS);
                    return true;
                }
                int clickGuiNavY = panelY + NAV_ROW_CLICKGUI_Y;
                if (mouseX >= lx && mouseX < lx + navHitW && mouseY >= clickGuiNavY && mouseY < clickGuiNavY + 16) {
                    selectCombatSubTab(CombatSubTab.CLICK_GUI);
                    return true;
                }
            }
            if (authenticated && handleCombatContentClick(mouseX, mouseY, 1f)) {
                return true;
            }
        } else if (button == 1) {
            if (authenticated && tab == Tab.COMBAT
                    && (combatSubTab == CombatSubTab.MODULES || combatSubTab == CombatSubTab.VISUALS)) {
                int cx = panelX + GAP_X;
                if (handleCombatSubTabRightClick(mouseX, mouseY, 1f, cx, panelY)) {
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && authenticated && tab == Tab.COMBAT) {
            int cx = panelX + GAP_X;
            if (combatSubTab == CombatSubTab.MODULES
                    && hitboxSliderDragging && hitboxModuleExpanded && hitboxModuleExpandAnim > 0.2f) {
                HitboxExpanderConfig.setExpandBlocks(expandFromSliderMouse(mouseX, cx));
                return true;
            }
            if (combatSubTab == CombatSubTab.MODULES) {
                if (aaFovSliderDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setFov(fovFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaDistanceSliderDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setRadius(aaRadiusFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaXSpeedSliderDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setYawSpeed(aaSpeedFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaYSpeedSliderDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setPitchSpeed(aaSpeedFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaSpeedChangeDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setSpeedChangeMs(aaMsFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaRandomDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setRandomization(aaRandomFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaWaitDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setWaitForMs(aaMsFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (aaSlotSliderDragging && aaModuleExpanded && aaModuleExpandAnim > 0.2f) {
                    AimAssistConfig.setHotbarSlot(slotFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (tbDelayDragging && triggerbotModuleExpanded && triggerbotModuleExpandAnim > 0.2f) {
                    TriggerbotConfig.setDelayTicks(triggerDelayTicksFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (tbSlotDragging && triggerbotModuleExpanded && triggerbotModuleExpandAnim > 0.2f) {
                    TriggerbotConfig.setHotbarSlot(hotbarSlotFromSliderMouse(mouseX, cx));
                    return true;
                }
            }
            if (combatSubTab == CombatSubTab.VISUALS) {
                if (storageEspOpacitySliderDragging && storageEspModuleExpanded && storageEspModuleExpandAnim > 0.2f) {
                    StorageEspConfig.setAlpha(alphaFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (storageEspDistanceSliderDragging && storageEspModuleExpanded && storageEspModuleExpandAnim > 0.2f) {
                    StorageEspConfig.setMaxDistanceBlocks(distanceFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (playerEspOpacitySliderDragging && playerEspModuleExpanded && playerEspModuleExpandAnim > 0.2f) {
                    PlayerEspConfig.setAlpha(alphaFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (playerEspDistanceSliderDragging && playerEspModuleExpanded && playerEspModuleExpandAnim > 0.2f) {
                    PlayerEspConfig.setMaxDistanceBlocks(distanceFromSliderMouse(mouseX, cx));
                    return true;
                }
                if (playerEspLineWidthSliderDragging && playerEspModuleExpanded && playerEspModuleExpandAnim > 0.2f) {
                    PlayerEspConfig.setLineWidth(lineWidthFromSliderMouse(mouseX, cx));
                    return true;
                }
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            hitboxSliderDragging = false;
            storageEspOpacitySliderDragging = false;
            storageEspDistanceSliderDragging = false;
            playerEspOpacitySliderDragging = false;
            playerEspDistanceSliderDragging = false;
            playerEspLineWidthSliderDragging = false;
            aaFovSliderDragging = false;
            aaDistanceSliderDragging = false;
            aaXSpeedSliderDragging = false;
            aaYSpeedSliderDragging = false;
            aaSpeedChangeDragging = false;
            aaRandomDragging = false;
            aaWaitDragging = false;
            aaSlotSliderDragging = false;
            tbDelayDragging = false;
            tbSlotDragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void drawColorGrid(DrawContext context, int gx, int gy, float gridAlpha, int mouseX, int mouseY, int selectionRgb, int borderArgb) {
        int current = selectionRgb & 0xFFFFFF;
        int stride = GRID_CELL + GRID_GAP;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = row * GRID_COLS + col;
                if (idx >= ACCENT_PRESETS.length) {
                    break;
                }
                int c = ACCENT_PRESETS[idx];
                int x0 = gx + col * stride;
                int y0 = gy + row * stride;
                boolean sel = (c & 0xFFFFFF) == current;
                boolean hover = mouseX >= x0 && mouseX < x0 + GRID_CELL && mouseY >= y0 && mouseY < y0 + GRID_CELL;
                int border = sel ? borderArgb : (hover ? 0xFFFFFFFF : C_GRID_BORDER);
                float bA = gridAlpha * (sel || hover ? 1f : 0.45f);
                int rr = Math.min(COLOR_SWATCH_CORNER_R, GRID_CELL / 2);
                GuiRounded.fillRoundedBorder(
                        context,
                        x0,
                        y0,
                        GRID_CELL,
                        GRID_CELL,
                        rr,
                        mulAlpha(border, bA),
                        mulAlpha(c, gridAlpha)
                );
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (closing) {
            closeAnim = Math.min(1f, closeAnim + delta * CLOSE_ANIM_SPEED);
            if (closeAnim >= 1f) {
                finishClose();
                return;
            }
        } else {
            openAnim = Math.min(1f, openAnim + delta * OPEN_ANIM_SPEED);
        }

        tabContentAnim = Math.min(1f, tabContentAnim + delta * TAB_CONTENT_SPEED);
        combatSubTabAnim = Math.min(1f, combatSubTabAnim + delta * TAB_CONTENT_SPEED);
        float hitboxTarget = hitboxModuleExpanded ? 1f : 0f;
        float step = delta * HITBOX_MODULE_ANIM_SPEED;
        if (hitboxModuleExpandAnim < hitboxTarget) {
            hitboxModuleExpandAnim = Math.min(hitboxTarget, hitboxModuleExpandAnim + step);
        } else if (hitboxModuleExpandAnim > hitboxTarget) {
            hitboxModuleExpandAnim = Math.max(hitboxTarget, hitboxModuleExpandAnim - step);
        }
        float storageTarget = storageEspModuleExpanded ? 1f : 0f;
        if (storageEspModuleExpandAnim < storageTarget) {
            storageEspModuleExpandAnim = Math.min(storageTarget, storageEspModuleExpandAnim + step);
        } else if (storageEspModuleExpandAnim > storageTarget) {
            storageEspModuleExpandAnim = Math.max(storageTarget, storageEspModuleExpandAnim - step);
        }
        float playerEspTarget = playerEspModuleExpanded ? 1f : 0f;
        if (playerEspModuleExpandAnim < playerEspTarget) {
            playerEspModuleExpandAnim = Math.min(playerEspTarget, playerEspModuleExpandAnim + step);
        } else if (playerEspModuleExpandAnim > playerEspTarget) {
            playerEspModuleExpandAnim = Math.max(playerEspTarget, playerEspModuleExpandAnim - step);
        }
        float aaTarget = aaModuleExpanded ? 1f : 0f;
        if (aaModuleExpandAnim < aaTarget) {
            aaModuleExpandAnim = Math.min(aaTarget, aaModuleExpandAnim + step);
        } else if (aaModuleExpandAnim > aaTarget) {
            aaModuleExpandAnim = Math.max(aaTarget, aaModuleExpandAnim - step);
        }

        float triggerbotTarget = triggerbotModuleExpanded ? 1f : 0f;
        if (triggerbotModuleExpandAnim < triggerbotTarget) {
            triggerbotModuleExpandAnim = Math.min(triggerbotTarget, triggerbotModuleExpandAnim + step);
        } else if (triggerbotModuleExpandAnim > triggerbotTarget) {
            triggerbotModuleExpandAnim = Math.max(triggerbotTarget, triggerbotModuleExpandAnim - step);
        }
        updateRightPaneFade(delta);

        layoutPanelFrame();
        syncLoginWidgets();

        float openE = easeOutCubic(openAnim);
        float screenVis = closing ? (1f - easeInCubic(closeAnim)) : openE;
        float tabEase = easeOutCubic(tabContentAnim);
        float paneA = screenVis * rightPaneAlpha * tabEase;
        float subContentA = paneA * easeOutCubic(combatSubTabAnim);
        int accent = accentColor();

        int dimAlpha = (int) (0xE0 * screenVis);
        context.fill(0, 0, width, height, (dimAlpha << 24) | 0x101010);

        int px = panelX;
        int py = panelY;

        GuiRounded.fillRoundedBorder(
                context,
                px,
                py,
                PANEL_W,
                panelH,
                PANEL_CORNER_R,
                mulAlpha(C_BORDER, screenVis),
                mulAlpha(C_PANEL, screenVis)
        );

        context.drawTextWithShadow(textRenderer, Text.translatable("yourmod.gui.title"), px + 10, py + 8, mulAlpha(accent, screenVis));

        int lineFullW = PANEL_W - 16;
        int lineW = Math.max(0, (int) (lineFullW * openE));
        int lineX = px + 8 + (lineFullW - lineW) / 2;
        if (lineW > 0) {
            GuiRounded.fillRoundedRect(context, lineX, py + 22, lineW, 2, 1, mulAlpha(accent, screenVis));
        }

        int tabNavX = px + 12;
        int modulesNavY = py + NAV_ROW_MODULES_Y;
        int visualsNavY = py + NAV_ROW_VISUALS_Y;
        int clickGuiNavY = py + NAV_ROW_CLICKGUI_Y;
        if (!authenticated) {
            if (tab == Tab.LOGIN) {
                GuiRounded.fillRoundedRect(
                        context,
                        tabNavX - 3,
                        modulesNavY - 1,
                        2,
                        11,
                        TAB_INDICATOR_CORNER_R,
                        mulAlpha(accent, paneA)
                );
            }
            drawTextPlain(
                    context,
                    Text.translatable("yourmod.gui.tab_login"),
                    tabNavX,
                    modulesNavY,
                    mulAlpha(tab == Tab.LOGIN ? accent : C_TAB_IDLE, screenVis)
            );
        } else {
            if (combatSubTab == CombatSubTab.MODULES) {
                GuiRounded.fillRoundedRect(
                        context,
                        tabNavX - 3,
                        modulesNavY - 1,
                        2,
                        11,
                        TAB_INDICATOR_CORNER_R,
                        mulAlpha(accent, paneA)
                );
            }
            drawTextPlain(
                    context,
                    Text.translatable("yourmod.gui.tab_combat"),
                    tabNavX,
                    modulesNavY,
                    mulAlpha(combatSubTab == CombatSubTab.MODULES ? accent : C_TAB_IDLE, screenVis)
            );
            if (combatSubTab == CombatSubTab.VISUALS) {
                GuiRounded.fillRoundedRect(
                        context,
                        tabNavX - 3,
                        visualsNavY - 1,
                        2,
                        11,
                        TAB_INDICATOR_CORNER_R,
                        mulAlpha(accent, paneA)
                );
            }
            drawTextPlain(
                    context,
                    Text.translatable("yourmod.gui.combat_sub.visuals"),
                    tabNavX,
                    visualsNavY,
                    mulAlpha(combatSubTab == CombatSubTab.VISUALS ? accent : C_TAB_IDLE, screenVis)
            );
            if (combatSubTab == CombatSubTab.CLICK_GUI) {
                GuiRounded.fillRoundedRect(
                        context,
                        tabNavX - 3,
                        clickGuiNavY - 1,
                        2,
                        11,
                        TAB_INDICATOR_CORNER_R,
                        mulAlpha(accent, paneA)
                );
            }
            drawTextPlain(
                    context,
                    Text.translatable("yourmod.gui.combat_sub.clickgui"),
                    tabNavX,
                    clickGuiNavY,
                    mulAlpha(combatSubTab == CombatSubTab.CLICK_GUI ? accent : C_TAB_IDLE, screenVis)
            );
        }

        int cx = px + GAP_X;

        if (tab == Tab.LOGIN) {
            if (!authenticated) {
                context.drawTextWithShadow(textRenderer, Text.translatable("yourmod.gui.username_label"), cx, py + LOGIN_USER_LABEL_Y, mulAlpha(C_MUTED, paneA));
                GuiRounded.fillRoundedBorder(
                        context,
                        cx,
                        py + LOGIN_USER_FIELD_Y,
                        FIELD_W,
                        FIELD_H,
                        INPUT_FIELD_CORNER_R,
                        mulAlpha(C_BORDER, paneA),
                        mulAlpha(C_INPUT, paneA)
                );
                context.drawTextWithShadow(textRenderer, Text.translatable("yourmod.gui.password_label"), cx, py + LOGIN_PASS_LABEL_Y, mulAlpha(C_MUTED, paneA));
                GuiRounded.fillRoundedBorder(
                        context,
                        cx,
                        py + LOGIN_PASS_FIELD_Y,
                        FIELD_W,
                        FIELD_H,
                        INPUT_FIELD_CORNER_R,
                        mulAlpha(C_BORDER, paneA),
                        mulAlpha(C_INPUT, paneA)
                );
                if (authError != null) {
                    context.drawTextWithShadow(textRenderer, authError, cx, py + LOGIN_ERROR_Y, mulAlpha(C_ERROR, paneA));
                }
            }
        } else {
            if (combatSubTab == CombatSubTab.MODULES) {
                int titleY = py + COMBAT_RIGHT_CONTENT_Y;
                float expandEase = easeOutCubic(MathHelper.clamp(hitboxModuleExpandAnim, 0f, 1f));
                float bodyA = subContentA * expandEase;
                drawHitboxModuleOutline(
                        context,
                        cx,
                        py,
                        subContentA,
                        hitboxModuleExpandAnim,
                        mulAlpha(C_PANEL, paneA),
                        HitboxExpanderConfig.isEnabled(),
                        accent
                );
                String chevron = expandEase > 0.5f ? "\u25BE" : "\u25B8";
                int chevronW = textRenderer.getWidth(chevron);
                drawTextPlain(context, Text.literal(chevron), cx, titleY, mulAlpha(C_MUTED, subContentA));
                int nameX = cx + chevronW + 4;
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.hitbox_expander.name"),
                        nameX,
                        titleY,
                        mulAlpha(C_MUTED, subContentA)
                );
                String onOff = HitboxExpanderConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int onOffW = textRenderer.getWidth(onOff);
                int onOffX = cx + FIELD_W - onOffW;
                drawTextPlain(context, Text.literal(onOff), onOffX, titleY, mulAlpha(HitboxExpanderConfig.isEnabled() ? accent : C_MUTED, subContentA));

                HitboxTitleLayout hitboxTitle = hitboxTitleLayout(cx, py);
                Text keyText = listeningModule == ClientModule.HITBOX_EXPANDER
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.HITBOX_EXPANDER.binding().getBoundKeyLocalizedText();
                String keyBtnStr = keyText.getString();
                if (keyBtnStr.length() > 10) {
                    keyBtnStr = keyBtnStr.substring(0, 10) + "\u2026";
                }
                int keyBorder = listeningModule == ClientModule.HITBOX_EXPANDER
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        hitboxTitle.keybindX(),
                        hitboxTitle.keybindY(),
                        hitboxTitle.keybindW(),
                        hitboxTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        keyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int keyTextX = hitboxTitle.keybindX() + (hitboxTitle.keybindW() - textRenderer.getWidth(keyBtnStr)) / 2;
                int keyTextY = hitboxTitle.keybindY() + (hitboxTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(keyBtnStr),
                        keyTextX,
                        keyTextY,
                        mulAlpha(listeningModule == ClientModule.HITBOX_EXPANDER ? accent : C_MUTED, subContentA)
                );

                if (hitboxModuleExpandAnim > 0.01f) {
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.hitbox_expander.expand"),
                            cx,
                            py + HITBOX_SLIDER_LABEL_Y,
                            mulAlpha(C_MUTED, bodyA)
                    );
                    int trackY = py + HITBOX_SLIDER_TRACK_Y;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            trackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, bodyA)
                    );
                    float expand = HitboxExpanderConfig.getExpandBlocks();
                    float sliderT = expand / 5f;
                    int thumbX = cx + (int) (sliderT * (FIELD_W - 8));
                    int thumbY = trackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            thumbX,
                            thumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, bodyA)
                    );

                    String valStr = String.format(Locale.US, "%.2f", expand);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.hitbox_expander.blocks", valStr),
                            cx,
                            py + HITBOX_SLIDER_VALUE_Y,
                            mulAlpha(C_MUTED, bodyA * 0.85f)
                    );

                    int hColorY = hitboxColorLabelY(py);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.hitbox_expander.color"),
                            cx,
                            hColorY,
                            mulAlpha(C_MUTED, bodyA)
                    );
                    drawColorGrid(
                            context,
                            colorGridLeft(cx),
                            hitboxColorGridTop(py),
                            bodyA,
                            mouseX,
                            mouseY,
                            HitboxExpanderConfig.getHitboxColorArgb(),
                            HitboxExpanderConfig.getHitboxColorArgb()
                    );
                }

                int aaBase = combatAaBaseY(py);
                float aaExpandEase = easeOutCubic(MathHelper.clamp(aaModuleExpandAnim, 0f, 1f));
                drawAaModuleOutline(
                        context,
                        cx,
                        aaBase,
                        subContentA,
                        aaModuleExpandAnim,
                        mulAlpha(C_PANEL, paneA),
                        AimAssistConfig.isEnabled(),
                        accent
                );
                String aaChevron = aaExpandEase > 0.5f ? "\u25BE" : "\u25B8";
                int aaChevronW = textRenderer.getWidth(aaChevron);
                drawTextPlain(context, Text.literal(aaChevron), cx, aaBase, mulAlpha(C_MUTED, subContentA));
                int aaNameX = cx + aaChevronW + 4;
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.aa.name"),
                        aaNameX,
                        aaBase,
                        mulAlpha(C_MUTED, subContentA)
                );

                String aaOnOff = AimAssistConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int aaOnOffW = textRenderer.getWidth(aaOnOff);
                int aaOnOffX = cx + FIELD_W - aaOnOffW;
                drawTextPlain(
                        context,
                        Text.literal(aaOnOff),
                        aaOnOffX,
                        aaBase,
                        mulAlpha(AimAssistConfig.isEnabled() ? accent : C_MUTED, subContentA)
                );

                HitboxTitleLayout aaTitle = aaTitleLayout(cx, aaBase);
                Text aaKeyText = listeningModule == ClientModule.AA
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.AA.binding().getBoundKeyLocalizedText();
                String aaKeyBtnStr = aaKeyText.getString();
                if (aaKeyBtnStr.length() > 10) {
                    aaKeyBtnStr = aaKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int aaKeyBorder = listeningModule == ClientModule.AA
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        aaTitle.keybindX(),
                        aaTitle.keybindY(),
                        aaTitle.keybindW(),
                        aaTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        aaKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int aaKeyTextX = aaTitle.keybindX() + (aaTitle.keybindW() - textRenderer.getWidth(aaKeyBtnStr)) / 2;
                int aaKeyTextY = aaTitle.keybindY() + (aaTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(aaKeyBtnStr),
                        aaKeyTextX,
                        aaKeyTextY,
                        mulAlpha(listeningModule == ClientModule.AA ? accent : C_MUTED, subContentA)
                );

                if (aaModuleExpandAnim > 0.01f) {
                    float aaBodyA = subContentA * aaExpandEase;
                    String on = Text.translatable("yourmod.gui.hitbox_expander.on").getString();
                    String off = Text.translatable("yourmod.gui.hitbox_expander.off").getString();

                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 0, "Tracker Aim", AimAssistConfig.isTrackerAim(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 1, "Stop @ tgt V", AimAssistConfig.isStopAtTargetVertical(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 2, "Stop @ tgt H", AimAssistConfig.isStopAtTargetHorizontal(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 3, "See Only", AimAssistConfig.isSeeOnly(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 4, "Look Nearest", AimAssistConfig.isLookAtNearest(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 5, "Horizontal", AimAssistConfig.isYawAssist(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 6, "Vertical", AimAssistConfig.isPitchAssist(), on, off);
                    drawAaToggleRow(context, cx, aaBase, aaBodyA, accent, 7, "LMB Only", AimAssistConfig.isOnlyOnLeftClick(), on, off);

                    String aimName = switch (AimAssistConfig.getAimAt()) {
                        case 1 -> "Chest";
                        case 2 -> "Legs";
                        default -> "Head";
                    };
                    drawAaCycleRow(context, cx, aaBase, aaBodyA, 8, "Aim At", aimName);

                    String lerpName = switch (AimAssistConfig.getLerpMode()) {
                        case 1 -> "Smoothstep";
                        case 2 -> "EaseOut";
                        default -> "Normal";
                    };
                    drawAaCycleRow(context, cx, aaBase, aaBodyA, 9, "Lerp", lerpName);

                    String posName = AimAssistConfig.getPosMode() == 1 ? "Lerped" : "Normal";
                    drawAaCycleRow(context, cx, aaBase, aaBodyA, 10, "Pos", posName);

                    float radius = AimAssistConfig.getRadius();
                    float fov = AimAssistConfig.getFov();
                    float ySpd = AimAssistConfig.getYawSpeed();
                    float pSpd = AimAssistConfig.getPitchSpeed();
                    int spdCh = AimAssistConfig.getSpeedChangeMs();
                    int rnd = AimAssistConfig.getRandomization();
                    int wait = AimAssistConfig.getWaitForMs();
                    int slot = AimAssistConfig.getHotbarSlot();

                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 0,
                            String.format(Locale.US, "Radius: %.1f", radius),
                            (radius - 0.1f) / (100f - 0.1f));
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 1,
                            String.format(Locale.US, "FOV: %.0f", fov),
                            (fov - 5f) / (360f - 5f));
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 2,
                            String.format(Locale.US, "Yaw spd: %.1f", ySpd),
                            ySpd / 10f);
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 3,
                            String.format(Locale.US, "Pitch spd: %.1f", pSpd),
                            pSpd / 10f);
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 4,
                            String.format(Locale.US, "Spd delay: %dms", spdCh),
                            spdCh / 1000f);
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 5,
                            String.format(Locale.US, "Chance: %d%%", rnd),
                            rnd / 100f);
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 6,
                            String.format(Locale.US, "Wait move: %dms", wait),
                            wait / 1000f);
                    drawAaSlider(context, cx, aaBase, aaBodyA, accent, 7,
                            slot == 0 ? "Slot: Any" : "Slot: " + slot,
                            slot / 9f);
                }

                int tbBase = combatTriggerbotBaseY(py);
                float tbExpandEase = easeOutCubic(MathHelper.clamp(triggerbotModuleExpandAnim, 0f, 1f));
                float tbBodyA = subContentA * tbExpandEase;
                drawTriggerbotModuleOutline(
                        context,
                        cx,
                        tbBase,
                        subContentA,
                        triggerbotModuleExpandAnim,
                        mulAlpha(C_PANEL, paneA),
                        TriggerbotConfig.isEnabled(),
                        accent
                );
                String tbChevron = tbExpandEase > 0.5f ? "\u25BE" : "\u25B8";
                int tbChevronW = textRenderer.getWidth(tbChevron);
                drawTextPlain(context, Text.literal(tbChevron), cx, tbBase, mulAlpha(C_MUTED, subContentA));
                int tbNameX = cx + tbChevronW + 4;
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.triggerbot.name"),
                        tbNameX,
                        tbBase,
                        mulAlpha(C_MUTED, subContentA)
                );
                String tbOnOff = TriggerbotConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int tbOnOffW = textRenderer.getWidth(tbOnOff);
                int tbOnOffX = cx + FIELD_W - tbOnOffW;
                drawTextPlain(
                        context,
                        Text.literal(tbOnOff),
                        tbOnOffX,
                        tbBase,
                        mulAlpha(TriggerbotConfig.isEnabled() ? accent : C_MUTED, subContentA)
                );
                HitboxTitleLayout tbTitle = triggerbotTitleLayout(cx, tbBase);
                Text tbKeyText = listeningModule == ClientModule.TRIGGERBOT
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.TRIGGERBOT.binding().getBoundKeyLocalizedText();
                String tbKeyBtnStr = tbKeyText.getString();
                if (tbKeyBtnStr.length() > 10) {
                    tbKeyBtnStr = tbKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int tbKeyBorder = listeningModule == ClientModule.TRIGGERBOT
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        tbTitle.keybindX(),
                        tbTitle.keybindY(),
                        tbTitle.keybindW(),
                        tbTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        tbKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int tbKeyTextX = tbTitle.keybindX() + (tbTitle.keybindW() - textRenderer.getWidth(tbKeyBtnStr)) / 2;
                int tbKeyTextY = tbTitle.keybindY() + (tbTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(tbKeyBtnStr),
                        tbKeyTextX,
                        tbKeyTextY,
                        mulAlpha(listeningModule == ClientModule.TRIGGERBOT ? accent : C_MUTED, subContentA)
                );

                if (triggerbotModuleExpandAnim > 0.01f) {
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.delay_ticks"),
                            cx,
                            tbBase + TB_TICK_LABEL_REL,
                            mulAlpha(C_MUTED, tbBodyA)
                    );
                    int tbDelayTrackY = tbBase + TB_TICK_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            tbDelayTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, tbBodyA)
                    );
                    int dTicks = TriggerbotConfig.getDelayTicks();
                    float dT = dTicks / 20f;
                    int tbDelayThumbX = cx + (int) (dT * (FIELD_W - 8));
                    GuiRounded.fillRoundedRect(
                            context,
                            tbDelayThumbX,
                            tbDelayTrackY - 2,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, tbBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.delay_value", String.valueOf(dTicks)),
                            cx,
                            tbBase + TB_TICK_VALUE_REL,
                            mulAlpha(C_MUTED, tbBodyA * 0.85f)
                    );

                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.hotbar_slot"),
                            cx,
                            tbBase + TB_SLOT_LABEL_REL,
                            mulAlpha(C_MUTED, tbBodyA)
                    );
                    int tbSlotTrackY = tbBase + TB_SLOT_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            tbSlotTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, tbBodyA)
                    );
                    int tbSlot = TriggerbotConfig.getHotbarSlot();
                    float slotFrac = (tbSlot - 1) / 8f;
                    int tbSlotThumbX = cx + (int) (slotFrac * (FIELD_W - 8));
                    GuiRounded.fillRoundedRect(
                            context,
                            tbSlotThumbX,
                            tbSlotTrackY - 2,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, tbBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.slot_value", String.valueOf(tbSlot)),
                            cx,
                            tbBase + TB_SLOT_VALUE_REL,
                            mulAlpha(C_MUTED, tbBodyA * 0.85f)
                    );

                    String prefOn = TriggerbotConfig.isPreferredCrits()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int prefY = tbBase + TB_PREFERRED_CRIT_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.preferred_crits"),
                            cx,
                            prefY,
                            mulAlpha(C_MUTED, tbBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.literal(prefOn),
                            cx + FIELD_W - textRenderer.getWidth(prefOn),
                            prefY,
                            mulAlpha(TriggerbotConfig.isPreferredCrits() ? accent : C_MUTED, tbBodyA)
                    );

                    String simOn = TriggerbotConfig.isMouseSimulation()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int simY = tbBase + TB_MOUSE_SIM_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.mouse_sim"),
                            cx,
                            simY,
                            mulAlpha(C_MUTED, tbBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.literal(simOn),
                            cx + FIELD_W - textRenderer.getWidth(simOn),
                            simY,
                            mulAlpha(TriggerbotConfig.isMouseSimulation() ? accent : C_MUTED, tbBodyA)
                    );

                    String sndOn = TriggerbotConfig.isClickSound()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int sndY = tbBase + TB_CLICK_SOUND_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.triggerbot.click_sound"),
                            cx,
                            sndY,
                            mulAlpha(C_MUTED, tbBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.literal(sndOn),
                            cx + FIELD_W - textRenderer.getWidth(sndOn),
                            sndY,
                            mulAlpha(TriggerbotConfig.isClickSound() ? accent : C_MUTED, tbBodyA)
                    );
                }
            } else if (combatSubTab == CombatSubTab.VISUALS) {
                int storageBase = py + COMBAT_RIGHT_CONTENT_Y;
                float storageExpandEase = easeOutCubic(MathHelper.clamp(storageEspModuleExpandAnim, 0f, 1f));
                float storageBodyA = subContentA * storageExpandEase;
                drawStorageModuleOutline(
                        context,
                        cx,
                        storageBase,
                        subContentA,
                        storageEspModuleExpandAnim,
                        mulAlpha(C_PANEL, paneA),
                        StorageEspConfig.isEnabled(),
                        accent
                );
                String storageChevron = storageExpandEase > 0.5f ? "\u25BE" : "\u25B8";
                int storageChevronW = textRenderer.getWidth(storageChevron);
                drawTextPlain(context, Text.literal(storageChevron), cx, storageBase, mulAlpha(C_MUTED, subContentA));
                int storageNameX = cx + storageChevronW + 4;
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.storage_esp.name"),
                        storageNameX,
                        storageBase,
                        mulAlpha(C_MUTED, subContentA)
                );
                String storageOnOff = StorageEspConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int storageOnOffW = textRenderer.getWidth(storageOnOff);
                int storageOnOffX = cx + FIELD_W - storageOnOffW;
                drawTextPlain(
                        context,
                        Text.literal(storageOnOff),
                        storageOnOffX,
                        storageBase,
                        mulAlpha(StorageEspConfig.isEnabled() ? accent : C_MUTED, subContentA)
                );

                HitboxTitleLayout storageTitle = storageTitleLayout(cx, storageBase);
                Text storageKeyText = listeningModule == ClientModule.STORAGE_ESP
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.STORAGE_ESP.binding().getBoundKeyLocalizedText();
                String storageKeyBtnStr = storageKeyText.getString();
                if (storageKeyBtnStr.length() > 10) {
                    storageKeyBtnStr = storageKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int storageKeyBorder = listeningModule == ClientModule.STORAGE_ESP
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        storageTitle.keybindX(),
                        storageTitle.keybindY(),
                        storageTitle.keybindW(),
                        storageTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        storageKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int storageKeyTextX = storageTitle.keybindX() + (storageTitle.keybindW() - textRenderer.getWidth(storageKeyBtnStr)) / 2;
                int storageKeyTextY = storageTitle.keybindY() + (storageTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(storageKeyBtnStr),
                        storageKeyTextX,
                        storageKeyTextY,
                        mulAlpha(listeningModule == ClientModule.STORAGE_ESP ? accent : C_MUTED, subContentA)
                );

                if (storageEspModuleExpandAnim > 0.01f) {
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.opacity"),
                            cx,
                            storageBase + STORAGE_SLIDER_LABEL_REL,
                            mulAlpha(C_MUTED, storageBodyA)
                    );
                    int storageTrackY = storageBase + STORAGE_SLIDER_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            storageTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, storageBodyA)
                    );
                    int alphaVal = StorageEspConfig.getAlpha();
                    float storageSliderT = (alphaVal - 1) / 254f;
                    int storageThumbX = cx + (int) (storageSliderT * (FIELD_W - 8));
                    int storageThumbY = storageTrackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            storageThumbX,
                            storageThumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, storageBodyA)
                    );
                    String alphaStr = String.valueOf(alphaVal);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.opacity_value", alphaStr),
                            cx,
                            storageBase + STORAGE_SLIDER_VALUE_REL,
                            mulAlpha(C_MUTED, storageBodyA * 0.85f)
                    );

                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.distance"),
                            cx,
                            storageBase + STORAGE_DISTANCE_LABEL_REL,
                            mulAlpha(C_MUTED, storageBodyA)
                    );
                    int storageDistTrackY = storageBase + STORAGE_DISTANCE_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            storageDistTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, storageBodyA)
                    );
                    int distVal = StorageEspConfig.getMaxDistanceBlocks();
                    float distSliderT = (distVal - 8) / (256f - 8f);
                    int distThumbX = cx + (int) (distSliderT * (FIELD_W - 8));
                    int distThumbY = storageDistTrackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            distThumbX,
                            distThumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, storageBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.distance_value", String.valueOf(distVal)),
                            cx,
                            storageBase + STORAGE_DISTANCE_VALUE_REL,
                            mulAlpha(C_MUTED, storageBodyA * 0.85f)
                    );

                    String donutOnOff = StorageEspConfig.isDonutBypass()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int donutY = storageBase + STORAGE_DONUT_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.donut_bypass"),
                            cx,
                            donutY,
                            mulAlpha(C_MUTED, storageBodyA)
                    );
                    int donutOnOffW = textRenderer.getWidth(donutOnOff);
                    drawTextPlain(
                            context,
                            Text.literal(donutOnOff),
                            cx + FIELD_W - donutOnOffW,
                            donutY,
                            mulAlpha(StorageEspConfig.isDonutBypass() ? accent : C_MUTED, storageBodyA)
                    );

                    int storageColorLabelY = storageColorLabelY(storageBase);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.color"),
                            cx,
                            storageColorLabelY,
                            mulAlpha(C_MUTED, storageBodyA)
                    );
                    drawColorGrid(
                            context,
                            colorGridLeft(cx),
                            storageColorGridTop(storageBase),
                            storageBodyA,
                            mouseX,
                            mouseY,
                            StorageEspConfig.getBoxColorArgb(),
                            StorageEspConfig.getBoxColorArgb()
                    );
                }

                int playerBase = visualsPlayerEspBaseY(storageBase);
                float playerExpandEase = easeOutCubic(MathHelper.clamp(playerEspModuleExpandAnim, 0f, 1f));
                float playerBodyA = subContentA * playerExpandEase;
                drawPlayerEspModuleOutline(
                        context,
                        cx,
                        playerBase,
                        subContentA,
                        playerEspModuleExpandAnim,
                        mulAlpha(C_PANEL, paneA),
                        PlayerEspConfig.isEnabled(),
                        accent
                );
                String playerChevron = playerExpandEase > 0.5f ? "\u25BE" : "\u25B8";
                int playerChevronW = textRenderer.getWidth(playerChevron);
                drawTextPlain(context, Text.literal(playerChevron), cx, playerBase, mulAlpha(C_MUTED, subContentA));
                int playerNameX = cx + playerChevronW + 4;
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.player_esp.name"),
                        playerNameX,
                        playerBase,
                        mulAlpha(C_MUTED, subContentA)
                );
                String playerOnOff = PlayerEspConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int playerOnOffW = textRenderer.getWidth(playerOnOff);
                int playerOnOffX = cx + FIELD_W - playerOnOffW;
                drawTextPlain(
                        context,
                        Text.literal(playerOnOff),
                        playerOnOffX,
                        playerBase,
                        mulAlpha(PlayerEspConfig.isEnabled() ? accent : C_MUTED, subContentA)
                );

                HitboxTitleLayout playerTitle = playerEspTitleLayout(cx, playerBase);
                Text playerKeyText = listeningModule == ClientModule.PLAYER_ESP
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.PLAYER_ESP.binding().getBoundKeyLocalizedText();
                String playerKeyBtnStr = playerKeyText.getString();
                if (playerKeyBtnStr.length() > 10) {
                    playerKeyBtnStr = playerKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int playerKeyBorder = listeningModule == ClientModule.PLAYER_ESP
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        playerTitle.keybindX(),
                        playerTitle.keybindY(),
                        playerTitle.keybindW(),
                        playerTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        playerKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int playerKeyTextX = playerTitle.keybindX() + (playerTitle.keybindW() - textRenderer.getWidth(playerKeyBtnStr)) / 2;
                int playerKeyTextY = playerTitle.keybindY() + (playerTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(playerKeyBtnStr),
                        playerKeyTextX,
                        playerKeyTextY,
                        mulAlpha(listeningModule == ClientModule.PLAYER_ESP ? accent : C_MUTED, subContentA)
                );

                if (playerEspModuleExpandAnim > 0.01f) {
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.opacity"),
                            cx,
                            playerBase + STORAGE_SLIDER_LABEL_REL,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    int playerTrackY = playerBase + STORAGE_SLIDER_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            playerTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, playerBodyA)
                    );
                    int playerAlphaVal = PlayerEspConfig.getAlpha();
                    float playerSliderT = (playerAlphaVal - 1) / 254f;
                    int playerThumbX = cx + (int) (playerSliderT * (FIELD_W - 8));
                    int playerThumbY = playerTrackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            playerThumbX,
                            playerThumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, playerBodyA)
                    );
                    String playerAlphaStr = String.valueOf(playerAlphaVal);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.opacity_value", playerAlphaStr),
                            cx,
                            playerBase + STORAGE_SLIDER_VALUE_REL,
                            mulAlpha(C_MUTED, playerBodyA * 0.85f)
                    );

                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.distance"),
                            cx,
                            playerBase + STORAGE_DISTANCE_LABEL_REL,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    int playerDistTrackY = playerBase + STORAGE_DISTANCE_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            playerDistTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, playerBodyA)
                    );
                    int playerDistVal = PlayerEspConfig.getMaxDistanceBlocks();
                    float playerDistSliderT = (playerDistVal - 8) / (256f - 8f);
                    int playerDistThumbX = cx + (int) (playerDistSliderT * (FIELD_W - 8));
                    int playerDistThumbY = playerDistTrackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            playerDistThumbX,
                            playerDistThumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, playerBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.storage_esp.distance_value", String.valueOf(playerDistVal)),
                            cx,
                            playerBase + STORAGE_DISTANCE_VALUE_REL,
                            mulAlpha(C_MUTED, playerBodyA * 0.85f)
                    );

                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.mode"),
                            cx,
                            playerBase + PLAYER_ESP_MODE_ROW_REL,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    String modeStr = switch (PlayerEspConfig.getMode()) {
                        case THREE_D -> Text.translatable("yourmod.gui.player_esp.mode_3d").getString();
                        case TWO_D -> Text.translatable("yourmod.gui.player_esp.mode_2d").getString();
                        case SKELETON -> Text.translatable("yourmod.gui.player_esp.mode_skeleton").getString();
                    };
                    int modeStrW = textRenderer.getWidth(modeStr);
                    drawTextPlain(
                            context,
                            Text.literal(modeStr),
                            cx + FIELD_W - modeStrW,
                            playerBase + PLAYER_ESP_MODE_ROW_REL,
                            mulAlpha(accent, playerBodyA)
                    );

                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.line_width"),
                            cx,
                            playerBase + PLAYER_ESP_LINE_WIDTH_LABEL_REL,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    int playerLineWTrackY = playerBase + PLAYER_ESP_LINE_WIDTH_TRACK_REL;
                    GuiRounded.fillRoundedRect(
                            context,
                            cx,
                            playerLineWTrackY,
                            FIELD_W,
                            4,
                            SLIDER_TRACK_CORNER_R,
                            mulAlpha(C_INPUT, playerBodyA)
                    );
                    int lwVal = PlayerEspConfig.getLineWidth();
                    float lwT = (lwVal - 1) / 11f;
                    int lwThumbX = cx + (int) (lwT * (FIELD_W - 8));
                    int lwThumbY = playerLineWTrackY - 2;
                    GuiRounded.fillRoundedRect(
                            context,
                            lwThumbX,
                            lwThumbY,
                            8,
                            8,
                            SLIDER_THUMB_CORNER_R,
                            mulAlpha(accent, playerBodyA)
                    );
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.line_width_value", String.valueOf(lwVal)),
                            cx,
                            playerBase + PLAYER_ESP_LINE_WIDTH_VALUE_REL,
                            mulAlpha(C_MUTED, playerBodyA * 0.85f)
                    );
                    String skOnOff = PlayerEspConfig.isSkeletonEnabled()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int skeletonY = playerBase + PLAYER_ESP_SKELETON_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.mode_skeleton"),
                            cx,
                            skeletonY,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    int skOnOffW = textRenderer.getWidth(skOnOff);
                    drawTextPlain(
                            context,
                            Text.literal(skOnOff),
                            cx + FIELD_W - skOnOffW,
                            skeletonY,
                            mulAlpha(PlayerEspConfig.isSkeletonEnabled() ? accent : C_MUTED, playerBodyA)
                    );

                    String trOnOff = PlayerEspConfig.isTracers()
                            ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                            : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                    int tracersY = playerBase + PLAYER_ESP_TRACERS_ROW_REL;
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.tracers"),
                            cx,
                            tracersY,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    int trOnOffW = textRenderer.getWidth(trOnOff);
                    drawTextPlain(
                            context,
                            Text.literal(trOnOff),
                            cx + FIELD_W - trOnOffW,
                            tracersY,
                            mulAlpha(PlayerEspConfig.isTracers() ? accent : C_MUTED, playerBodyA)
                    );

                    int playerColorLabelY = playerEspColorLabelY(playerBase);
                    drawTextPlain(
                            context,
                            Text.translatable("yourmod.gui.player_esp.color"),
                            cx,
                            playerColorLabelY,
                            mulAlpha(C_MUTED, playerBodyA)
                    );
                    drawColorGrid(
                            context,
                            colorGridLeft(cx),
                            playerEspColorGridTop(playerBase),
                            playerBodyA,
                            mouseX,
                            mouseY,
                            PlayerEspConfig.getBoxColorArgb(),
                            PlayerEspConfig.getBoxColorArgb()
                    );
                }

                // FreeCam (Visuals sub-tab): title + keybind + ON/OFF only.
                int freecamBase = visualsFreeCamBaseY(storageBase);
                drawFreeCamModuleOutline(
                        context,
                        cx,
                        freecamBase,
                        subContentA,
                        mulAlpha(C_PANEL, paneA),
                        FreeCamConfig.isEnabled(),
                        accent
                );

                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.freecam.name"),
                        cx + 4,
                        freecamBase,
                        mulAlpha(C_MUTED, subContentA)
                );

                String freecamOnOff = FreeCamConfig.isEnabled()
                        ? Text.translatable("yourmod.gui.hitbox_expander.on").getString()
                        : Text.translatable("yourmod.gui.hitbox_expander.off").getString();
                int freecamOnOffW = textRenderer.getWidth(freecamOnOff);
                int freecamOnOffX = cx + FIELD_W - freecamOnOffW;
                drawTextPlain(
                        context,
                        Text.literal(freecamOnOff),
                        freecamOnOffX,
                        freecamBase,
                        mulAlpha(FreeCamConfig.isEnabled() ? accent : C_MUTED, subContentA)
                );

                HitboxTitleLayout freecamTitle = freecamTitleLayout(cx, freecamBase);
                Text freecamKeyText = listeningModule == ClientModule.FREECAM
                        ? Text.translatable("yourmod.gui.press_key")
                        : ClientModule.FREECAM.binding().getBoundKeyLocalizedText();
                String freecamKeyBtnStr = freecamKeyText.getString();
                if (freecamKeyBtnStr.length() > 10) {
                    freecamKeyBtnStr = freecamKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int freecamKeyBorder = listeningModule == ClientModule.FREECAM
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        freecamTitle.keybindX(),
                        freecamTitle.keybindY(),
                        freecamTitle.keybindW(),
                        freecamTitle.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        freecamKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int freecamKeyTextX = freecamTitle.keybindX()
                        + (freecamTitle.keybindW() - textRenderer.getWidth(freecamKeyBtnStr)) / 2;
                int freecamKeyTextY = freecamTitle.keybindY()
                        + (freecamTitle.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(freecamKeyBtnStr),
                        freecamKeyTextX,
                        freecamKeyTextY,
                        mulAlpha(listeningModule == ClientModule.FREECAM ? accent : C_MUTED, subContentA)
                );
            } else {
                int openRowY = clickGuiOpenRowY(py);
                ClickGuiOpenKeyLayout openLayout = clickGuiOpenKeyLayout(cx, py);
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.open_client_gui"),
                        cx,
                        openRowY,
                        mulAlpha(C_MUTED, subContentA)
                );
                Text openKeyText = capturingOpenGuiKey
                        ? Text.translatable("yourmod.gui.press_key")
                        : OpenGuiKeyConfig.getKey().getLocalizedText();
                String openKeyBtnStr = openKeyText.getString();
                if (openKeyBtnStr.length() > 10) {
                    openKeyBtnStr = openKeyBtnStr.substring(0, 10) + "\u2026";
                }
                int openKeyBorder = capturingOpenGuiKey
                        ? mulAlpha(accent, subContentA)
                        : mulAlpha(C_BORDER, subContentA);
                GuiRounded.fillRoundedBorder(
                        context,
                        openLayout.keybindX(),
                        openLayout.keybindY(),
                        openLayout.keybindW(),
                        openLayout.keybindH(),
                        INPUT_FIELD_CORNER_R,
                        openKeyBorder,
                        mulAlpha(C_INPUT, subContentA)
                );
                int openKeyTextX = openLayout.keybindX() + (openLayout.keybindW() - textRenderer.getWidth(openKeyBtnStr)) / 2;
                int openKeyTextY = openLayout.keybindY() + (openLayout.keybindH() - textRenderer.fontHeight) / 2;
                drawTextPlain(
                        context,
                        Text.literal(openKeyBtnStr),
                        openKeyTextX,
                        openKeyTextY,
                        mulAlpha(capturingOpenGuiKey ? accent : C_MUTED, subContentA)
                );

                int hintY = clickGuiAccentLabelY(py);
                drawTextPlain(
                        context,
                        Text.translatable("yourmod.gui.clickgui_hint"),
                        cx,
                        hintY,
                        mulAlpha(C_MUTED, subContentA)
                );
                drawColorGrid(
                        context,
                        colorGridLeft(cx),
                        colorGridTop(py),
                        subContentA,
                        mouseX,
                        mouseY,
                        accentColor(),
                        accentColor()
                );
            }
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, screenVis);
        super.render(context, mouseX, mouseY, delta);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        LocalDate now = LocalDate.now();
        String left = DateTimeFormatter.ofPattern("MMM d ", Locale.ENGLISH).format(now);
        String year = String.valueOf(now.getYear());
        int fw = textRenderer.getWidth(left);
        int fx = px + 12;
        int fy = py + panelH - 16;
        context.drawTextWithShadow(textRenderer, Text.literal(left), fx, fy, mulAlpha(C_MUTED, screenVis));
        context.drawTextWithShadow(textRenderer, Text.literal(year), fx + fw, fy, mulAlpha(accent, screenVis));

        if (authenticated) {
            Text so = Text.translatable("yourmod.gui.sign_out");
            int soW = textRenderer.getWidth(so);
            int soX = px + PANEL_W - soW - 10;
            int soY = py + panelH - 14;
            boolean hover = isMouseOverSignOut(mouseX, mouseY);
            int soColor = hover ? accent : C_MUTED;
            context.drawTextWithShadow(textRenderer, so, soX, soY, mulAlpha(soColor, screenVis * rightPaneAlpha * tabEase));
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (capturingOpenGuiKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                capturingOpenGuiKey = false;
                OpenGuiKeyConfig.setKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                return true;
            }
            InputUtil.Key key = InputUtil.fromKeyCode(keyCode, scanCode);
            OpenGuiKeyConfig.setKey(key);
            capturingOpenGuiKey = false;
            return true;
        }
        if (listeningModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                ClientModule m = listeningModule;
                listeningModule = null;
                ModuleKeyBindsConfig.saveBinding(m, InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                return true;
            }
            InputUtil.Key key = InputUtil.fromKeyCode(keyCode, scanCode);
            ModuleKeyBindsConfig.saveBinding(listeningModule, key);
            listeningModule = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
