package dev.nitrohell.togglesprint.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

public class OptionsScreenProxy extends GuiOptions {

  private static final int BTN_ID = 9000;

  public OptionsScreenProxy(GuiScreen parent, GameSettings settings) {
    super(parent, settings);
  }

  @Override
  public void initGui() {
    super.initGui();
    buttonList.add(new GuiButton(
        BTN_ID, width / 2 - 155, height / 6 + 42, 150, 20, "ToggleSprint Options"));
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    super.actionPerformed(button);
    if (button.id == BTN_ID) {
      mc.gameSettings.saveOptions();
      mc.displayGuiScreen(new SettingsScreen(this));
    }
  }
}
