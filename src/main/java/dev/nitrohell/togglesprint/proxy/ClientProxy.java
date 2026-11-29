package dev.nitrohell.togglesprint.proxy;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import dev.nitrohell.togglesprint.HudRenderer;
import dev.nitrohell.togglesprint.ModEvents;
import dev.nitrohell.togglesprint.SprintPlayerBase;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {

  @Override
  public void registerEvents(FMLPreInitializationEvent event) {
    MinecraftForge.EVENT_BUS.register(HudRenderer.INSTANCE);
    MinecraftForge.EVENT_BUS.register(ModEvents.INSTANCE);
  }

  @Override
  public void initMod() {
    SprintPlayerBase.register();
  }
}
