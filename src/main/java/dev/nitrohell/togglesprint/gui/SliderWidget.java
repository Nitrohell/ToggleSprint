package dev.nitrohell.togglesprint.gui;

import java.text.DecimalFormat;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

public class SliderWidget extends GuiButton {

  private static final DecimalFormat DECIMAL = new DecimalFormat("#.00");

  private final String label;
  private final float minValue;
  private final float maxValue;
  private final boolean integers;

  private float ratio;
  boolean sliding;

  private Runnable onChange;

  private final String suffix;

  public SliderWidget(int id, int x, int y, int width, int height,
            String label, float min, float max, float initial, boolean integers) {
    this(id, x, y, width, height, label, "", min, max, initial, integers);
  }

  public SliderWidget(int id, int x, int y, int width, int height,
            String label, String suffix, float min, float max, float initial, boolean integers) {
    super(id, x, y, width, height, "");
    this.label = label;
    this.suffix = suffix;
    this.minValue = min;
    this.maxValue = max;
    this.integers = integers;
    this.ratio = clamp((initial - min) / (max - min));
    refreshLabel();
  }

  public SliderWidget onChange(Runnable callback) {
    this.onChange = callback;
    return this;
  }

  public float getValueAsFloat() {
    return (maxValue - minValue) * ratio + minValue;
  }

  public int getValueAsInt() {
    return Math.round(getValueAsFloat());
  }

  private void refreshLabel() {
    displayString = integers
        ? label + getValueAsInt() + suffix
        : label + DECIMAL.format(getValueAsFloat()) + suffix;
  }

  private static float clamp(float v) {
    return Math.max(0.0F, Math.min(1.0F, v));
  }

  private float ratioFromMouse(int mouseX) {
    return clamp((float) (mouseX - (xPosition + 4)) / (float) (width - 8));
  }

  @Override
  public int getHoverState(boolean isMouseOver) {
    return 0;
  }

  @Override
  protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
    if (!visible) {
      return;
    }

    if (sliding) {
      ratio = ratioFromMouse(mouseX);
      refreshLabel();
      if (onChange != null) {
        onChange.run();
      }
    }

    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    int knobX = xPosition + (int) (ratio * (float) (width - 8));
    drawTexturedModalRect(knobX, yPosition, 0, 66, 4, 20);
    drawTexturedModalRect(knobX + 4, yPosition, 196, 66, 4, 20);
  }

  @Override
  public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
    if (!super.mousePressed(mc, mouseX, mouseY)) {
      return false;
    }
    ratio = ratioFromMouse(mouseX);
    sliding = true;
    refreshLabel();
    if (onChange != null) {
      onChange.run();
    }
    return true;
  }

  @Override
  public void mouseReleased(int mouseX, int mouseY) {
    sliding = false;
  }
}
