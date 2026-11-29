package dev.nitrohell.togglesprint.gui;

import dev.nitrohell.togglesprint.StatusLabels;
import dev.nitrohell.togglesprint.StatusType;
import dev.nitrohell.togglesprint.ToggleSprintMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public class LabelsScreen extends GuiScreen {

  private static final int BTN_RESET = 1;
  private static final int BTN_SAVE = 2;
  private static final int BTN_CANCEL = 3;

  private final GuiScreen parent;
  private final List<FieldEntry> entries = new ArrayList<FieldEntry>();

  private static class FieldEntry {
    final StatusType type;
    final int colX;
    final int rowY;
    GuiTextField textField;

    FieldEntry(StatusType type, int colX, int rowY) {
      this.type = type;
      this.colX = colX;
      this.rowY = rowY;
    }
  }

  public LabelsScreen(GuiScreen parent) {
    this.parent = parent;
  }

  @Override
  public void initGui() {
    buttonList.clear();
    entries.clear();

    int midX = width / 2;
    int leftCol = midX - 155;
    int rightCol = midX + 5;

    StatusType[] allTypes = StatusType.values();
    int half = (allTypes.length + 1) / 2;
    int maxRows = Math.max(half, allTypes.length - half);

    int contentH = maxRows * 30;
    int startY = Math.max(30, (height - contentH) / 2);
    int contentBottom = startY + (maxRows - 1) * 30 + 10 + 16;
    int footerY = Math.max(contentBottom + 12, height - 30);

    for (int i = 0; i < allTypes.length; i++) {
      StatusType type = allTypes[i];
      int col = (i < half) ? leftCol : rightCol;
      int rowIdx = (i < half) ? i : (i - half);
      int y = startY + rowIdx * 30;

      FieldEntry entry = new FieldEntry(type, col, y);
      entry.textField = new GuiTextField(fontRendererObj, col, y + 10, 150, 16);
      entry.textField.setMaxStringLength(64);
      entry.textField.setText(StatusLabels.get(type));
      entries.add(entry);
    }

    buttonList.add(new GuiButton(BTN_RESET, midX - 155, footerY, 95, 20, "Reset Defaults"));
    buttonList.add(new GuiButton(BTN_SAVE, midX - 50, footerY, 95, 20, "Save"));
    buttonList.add(new GuiButton(BTN_CANCEL, midX + 55, footerY, 95, 20, "Cancel"));
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int button) {
    if (button == 0) {
      for (FieldEntry e : entries) {
        e.textField.mouseClicked(mouseX, mouseY, button);
      }
    }
    super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  protected void keyTyped(char c, int key) {
    if (key == 1) {
      mc.displayGuiScreen(parent);
      return;
    }

    if (key == 15) {
      cycleFocus();
      return;
    }

    for (FieldEntry e : entries) {
      if (e.textField.isFocused()) {
        e.textField.textboxKeyTyped(c, key);
        return;
      }
    }
  }

  private void cycleFocus() {
    int focusedIdx = -1;
    for (int i = 0; i < entries.size(); i++) {
      if (entries.get(i).textField.isFocused()) {
        focusedIdx = i;
        entries.get(i).textField.setFocused(false);
        break;
      }
    }

    int nextIdx = (focusedIdx + 1) % entries.size();
    entries.get(nextIdx).textField.setFocused(true);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    switch (button.id) {
      case BTN_RESET:
        for (FieldEntry e : entries) {
          e.textField.setText(e.type.defaultValue);
        }
        break;

      case BTN_SAVE:
        for (FieldEntry e : entries) {
          StatusLabels.set(e.type, e.textField.getText());
        }
        ToggleSprintMod.saveConfig();
        mc.displayGuiScreen(parent);
        break;

      case BTN_CANCEL:
        mc.displayGuiScreen(parent);
        break;

      default:
        break;
    }
  }

  @Override
  public void updateScreen() {
    for (FieldEntry e : entries) {
      e.textField.updateCursorCounter();
    }
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    drawDefaultBackground();

    int midX = width / 2;
    StatusType[] allTypes = StatusType.values();
    int half = (allTypes.length + 1) / 2;
    int maxRows = Math.max(half, allTypes.length - half);
    int startY = Math.max(30, (height - maxRows * 30) / 2);
    int titleY = Math.max(8, startY - 20);

    drawCenteredString(fontRendererObj, "Customize HUD Status Labels", midX, titleY, 0xFFFFFF);

    for (FieldEntry e : entries) {
      drawString(fontRendererObj, e.type.displayName, e.colX, e.rowY, 0xAAAAAA);
      e.textField.drawTextBox();
    }

    super.drawScreen(mouseX, mouseY, partialTicks);
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }
}
