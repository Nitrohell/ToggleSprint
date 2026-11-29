package dev.nitrohell.togglesprint.gui;

import dev.nitrohell.togglesprint.HudColor;
import dev.nitrohell.togglesprint.HudRenderer;
import dev.nitrohell.togglesprint.ToggleSprintMod;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class SettingsScreen extends GuiScreen {

  private static final int BTN_TOGGLE_SPRINT = 1;
  private static final int BTN_TOGGLE_SNEAK = 2;
  private static final int BTN_DOUBLE_TAP = 3;
  private static final int BTN_FLY_BOOST = 4;
  private static final int BTN_SHOW_HUD = 5;
  private static final int BTN_HUD_COLOR = 6;
  private static final int SLD_FLY_BOOST_AMT = 70;
  private static final int SLD_HUD_X = 50;
  private static final int SLD_HUD_Y = 60;
  private static final int BTN_EDIT_LABELS = 80;
  private static final int BTN_SAVE = 100;
  private static final int BTN_CANCEL = 110;

  private final GuiScreen parent;

  private GuiButton btnToggleSprint;
  private GuiButton btnToggleSneak;
  private GuiButton btnDoubleTap;
  private GuiButton btnFlyBoost;
  private GuiButton btnShowHud;
  private GuiButton btnHudColor;
  private SliderWidget sldFlyBoostAmount;
  private SliderWidget sldHudX;
  private SliderWidget sldHudY;
  private GuiButton btnEditLabels;

  private HudColor currentColor;

  private boolean hudVisibilityChanged;
  private boolean toggleSprintChanged;

  public SettingsScreen(GuiScreen parent) {
    this.parent = parent;
  }

  @Override
  public void initGui() {
    buttonList.clear();

    currentColor = HudColor.fromName(ToggleSprintMod.hudColor);

    int midX = width / 2;
    int leftCol = midX - 155;
    int rightCol = midX + 5;
    int contentBottom = row(5) + 20;
    int padding = 12;
    int footerY = Math.max(contentBottom + padding, height - 30);

    btnToggleSprint = new GuiButton(BTN_TOGGLE_SPRINT, leftCol, row(1), 150, 20,
        getToggleText("Toggle Sprint", ToggleSprintMod.toggleSprint));
    btnToggleSneak = new GuiButton(BTN_TOGGLE_SNEAK, rightCol, row(1), 150, 20,
        getToggleText("Toggle Sneak", ToggleSprintMod.toggleSneak));

    btnDoubleTap = new GuiButton(BTN_DOUBLE_TAP, leftCol, row(2), 150, 20,
        getToggleText("Double-Tap", ToggleSprintMod.doubleTap));
    btnFlyBoost = new GuiButton(BTN_FLY_BOOST, rightCol, row(2), 150, 20,
        getToggleText("Fly Boost", ToggleSprintMod.flyBoost));

    btnShowHud = new GuiButton(BTN_SHOW_HUD, leftCol, row(3), 150, 20,
        getToggleText("HUD Indicator", ToggleSprintMod.showHud));
    sldFlyBoostAmount = new SliderWidget(SLD_FLY_BOOST_AMT, rightCol, row(3), 150, 20,
        "Fly Boost: ", "x", 0.0F, 10.0F, (float) ToggleSprintMod.flyBoostAmount, false);

    sldHudX = new SliderWidget(SLD_HUD_X, leftCol, row(4), 150, 20,
        "HUD Pos X: ", 1, width - 25, ToggleSprintMod.hudX, true)
        .onChange(this::applyHudX);
    sldHudY = new SliderWidget(SLD_HUD_Y, rightCol, row(4), 150, 20,
        "HUD Pos Y: ", 1, height - 8, ToggleSprintMod.hudY, true)
        .onChange(this::applyHudY);

    btnHudColor = new GuiButton(BTN_HUD_COLOR, leftCol, row(5), 150, 20,
        "HUD Color: " + currentColor.getFormattedName());
    btnEditLabels = new GuiButton(BTN_EDIT_LABELS, rightCol, row(5), 150, 20,
        "Customize HUD Texts...");

    buttonList.add(btnToggleSprint);
    buttonList.add(btnToggleSneak);
    buttonList.add(btnDoubleTap);
    buttonList.add(btnFlyBoost);
    buttonList.add(btnShowHud);
    buttonList.add((GuiButton) sldFlyBoostAmount);
    buttonList.add((GuiButton) sldHudX);
    buttonList.add((GuiButton) sldHudY);
    buttonList.add(btnHudColor);
    buttonList.add(btnEditLabels);

    buttonList.add(new GuiButton(BTN_SAVE, leftCol, footerY, 150, 20, "Save Settings"));
    buttonList.add(new GuiButton(BTN_CANCEL, rightCol, footerY, 150, 20, "Cancel Changes"));
  }

  private int row(int n) {
    int startY = Math.max(34, (height - 28 - 140) / 2);
    return startY + (n - 1) * 24;
  }

  private static String getToggleText(String title, boolean state) {
    return title + ": " + (state ? "§aON" : "§cOFF");
  }

  @Override
  protected void mouseMovedOrUp(int mouseX, int mouseY, int which) {
    if (which == 0) {
      for (Object o : buttonList) {
        if (o instanceof SliderWidget) {
          SliderWidget s = (SliderWidget) o;
          if (s.sliding) {
            applySliderFinalValue(s);
          }
        }
      }
    }
    super.mouseMovedOrUp(mouseX, mouseY, which);
  }

  @Override
  protected void keyTyped(char c, int key) {
    if (key == 1) {
      cancel();
      return;
    }
    super.keyTyped(c, key);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    switch (button.id) {
      case BTN_TOGGLE_SPRINT:
        ToggleSprintMod.toggleSprint = !ToggleSprintMod.toggleSprint;
        btnToggleSprint.displayString =
            getToggleText("Toggle Sprint", ToggleSprintMod.toggleSprint);
        toggleSprintChanged = true;
        break;

      case BTN_TOGGLE_SNEAK:
        ToggleSprintMod.toggleSneak = !ToggleSprintMod.toggleSneak;
        btnToggleSneak.displayString =
            getToggleText("Toggle Sneak", ToggleSprintMod.toggleSneak);
        break;

      case BTN_DOUBLE_TAP:
        ToggleSprintMod.doubleTap = !ToggleSprintMod.doubleTap;
        btnDoubleTap.displayString = getToggleText("Double-Tap", ToggleSprintMod.doubleTap);
        break;

      case BTN_FLY_BOOST:
        ToggleSprintMod.flyBoost = !ToggleSprintMod.flyBoost;
        btnFlyBoost.displayString = getToggleText("Fly Boost", ToggleSprintMod.flyBoost);
        break;

      case BTN_SHOW_HUD:
        ToggleSprintMod.showHud = !ToggleSprintMod.showHud;
        btnShowHud.displayString = getToggleText("HUD Indicator", ToggleSprintMod.showHud);
        hudVisibilityChanged = true;
        break;

      case BTN_HUD_COLOR:
        HudColor[] colors = HudColor.values();
        int nextIdx = (currentColor.ordinal() + 1) % colors.length;
        currentColor = colors[nextIdx];
        btnHudColor.displayString = "HUD Color: " + currentColor.getFormattedName();
        ToggleSprintMod.hudColor = currentColor.name;
        break;

      case BTN_EDIT_LABELS:
        mc.displayGuiScreen(new LabelsScreen(this));
        break;

      case BTN_SAVE:
        save();
        break;

      case BTN_CANCEL:
        cancel();
        break;

      default:
        break;
    }
  }

  private void applyHudX() {
    ToggleSprintMod.hudX = sldHudX.getValueAsInt();
  }

  private void applyHudY() {
    ToggleSprintMod.hudY = sldHudY.getValueAsInt();
  }

  private void applySliderFinalValue(SliderWidget s) {
    if (s.id == SLD_FLY_BOOST_AMT) {
      ToggleSprintMod.flyBoostAmount = sldFlyBoostAmount.getValueAsFloat();
    }
  }

  private void save() {
    if (!ToggleSprintMod.showHud && hudVisibilityChanged) {
      HudRenderer.clearText();
    }
    if (toggleSprintChanged && mc.theWorld != null) {
      ToggleSprintMod.sprintWasDisabled = true;
    }

    ToggleSprintMod.hudColor = currentColor.name;
    ToggleSprintMod.hudX = sldHudX.getValueAsInt();
    ToggleSprintMod.hudY = sldHudY.getValueAsInt();
    ToggleSprintMod.flyBoostAmount = sldFlyBoostAmount.getValueAsFloat();

    ToggleSprintMod.saveConfig();
    reset();
    mc.displayGuiScreen(parent);
  }

  private void cancel() {
    ToggleSprintMod.loadConfig();
    reset();
    mc.displayGuiScreen(parent);
  }

  private void reset() {
    hudVisibilityChanged = false;
    toggleSprintChanged = false;
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    drawDefaultBackground();

    int midX = width / 2;
    int titleY = Math.max(10, row(1) - 20);

    drawCenteredString(fontRendererObj, "ToggleSprint Settings", midX, titleY, 0xFFFFFF);

    super.drawScreen(mouseX, mouseY, partialTicks);
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }
}
