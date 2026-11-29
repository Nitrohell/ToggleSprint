package dev.nitrohell.togglesprint;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public class HudRenderer {

  public static final HudRenderer INSTANCE = new HudRenderer();

  private static final Minecraft mc = Minecraft.getMinecraft();
  private static String text = "";

  @SubscribeEvent
  public void onOverlay(RenderGameOverlayEvent event) {
    if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
      return;
    }
    if (!ToggleSprintMod.showHud || text.isEmpty()) {
      return;
    }
    mc.fontRenderer.drawStringWithShadow(
        text, ToggleSprintMod.hudX, ToggleSprintMod.hudY, ToggleSprintMod.getHudColorRgb());
  }

  public static void setText(String s) {
    text = s != null ? s.replace('&', '§') : "";
  }

  public static void clearText() {
    text = "";
  }
}
