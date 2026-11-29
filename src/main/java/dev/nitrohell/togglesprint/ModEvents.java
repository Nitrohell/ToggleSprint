package dev.nitrohell.togglesprint;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import dev.nitrohell.togglesprint.gui.OptionsScreenProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraftforge.client.event.GuiOpenEvent;

public class ModEvents {

  public static final ModEvents INSTANCE = new ModEvents();

  private static final Minecraft mc = Minecraft.getMinecraft();

  @SubscribeEvent
  public void onGuiOpen(GuiOpenEvent event) {
    if (event.gui instanceof GuiOptions && mc.theWorld != null) {
      event.gui = new OptionsScreenProxy(new GuiIngameMenu(), mc.gameSettings);
    }
  }
}
