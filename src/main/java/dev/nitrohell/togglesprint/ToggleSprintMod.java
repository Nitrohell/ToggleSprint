package dev.nitrohell.togglesprint;

import java.io.File;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import dev.nitrohell.togglesprint.proxy.CommonProxy;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

@Mod(
  modid = ToggleSprintMod.MOD_ID,
  name = ToggleSprintMod.MOD_NAME,
  version = ToggleSprintMod.MOD_VERSION,
  guiFactory = "dev.nitrohell.togglesprint.gui.ModGuiFactory"
)
public class ToggleSprintMod {

  public static final String MOD_ID = "ToggleSprint";
  public static final String MOD_NAME = "ToggleSprint";
  public static final String MOD_VERSION = "1.0.0";

  public static Configuration config = null;
  public static File configFile = null;

  public static boolean toggleSprint = true;
  public static boolean toggleSneak = true;
  public static boolean showHud = true;
  public static int hudX = 1;
  public static int hudY = 1;
  public static boolean doubleTap = false;
  public static boolean flyBoost = false;
  public static double flyBoostAmount = 4.0;
  public static String hudColor = "White";

  public static int getHudColorRgb() {
    return HudColor.fromName(hudColor).rgb;
  }

  public static boolean sprintWasDisabled = false;

  @Instance(MOD_ID)
  public static ToggleSprintMod instance;

  @SidedProxy(
    clientSide = "dev.nitrohell.togglesprint.proxy.ClientProxy",
    serverSide = "dev.nitrohell.togglesprint.proxy.CommonProxy"
  )
  public static CommonProxy proxy;

  @EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    syncConfig(event.getSuggestedConfigurationFile(), true);
    proxy.registerEvents(event);
  }

  @EventHandler
  public void init(FMLInitializationEvent event) {
    proxy.initMod();
  }

  public static void loadConfig() {
    syncConfig(configFile, true);
  }

  public static void saveConfig() {
    syncConfig(configFile, false);
  }

  private static void syncConfig(File file, boolean load) {
    if (load) {
      config = new Configuration(file);
      config.load();
      configFile = file;
    }

    Property p;

    p = config.get(MOD_ID, "toggleSprint", toggleSprint,
        "Toggle sprint mode instead of holding the sprint key.");
    if (load) {
      toggleSprint = p.getBoolean(true);
    } else {
      p.set(toggleSprint);
    }

    p = config.get(MOD_ID, "toggleSneak", toggleSneak,
        "Toggle sneak mode instead of holding the sneak key.");
    if (load) {
      toggleSneak = p.getBoolean(true);
    } else {
      p.set(toggleSneak);
    }

    p = config.get(MOD_ID, "showHud", showHud,
        "Show movement status text on the HUD.");
    if (load) {
      showHud = p.getBoolean(true);
    } else {
      p.set(showHud);
    }

    p = config.get(MOD_ID, "hudX", hudX,
        "Horizontal position of the HUD indicator (1 = far left).");
    if (load) {
      hudX = p.getInt();
    } else {
      p.set(hudX);
    }

    p = config.get(MOD_ID, "hudY", hudY,
        "Vertical position of the HUD indicator (1 = top).");
    if (load) {
      hudY = p.getInt();
    } else {
      p.set(hudY);
    }

    p = config.get(MOD_ID, "doubleTap", doubleTap,
        "Allow double-tapping the forward key to start sprinting.");
    if (load) {
      doubleTap = p.getBoolean(false);
    } else {
      p.set(doubleTap);
    }

    p = config.get(MOD_ID, "flyBoost", flyBoost,
        "Enable speed boost when flying in creative mode.");
    if (load) {
      flyBoost = p.getBoolean(false);
    } else {
      p.set(flyBoost);
    }

    p = config.get(MOD_ID, "flyBoostAmount", flyBoostAmount,
        "Speed multiplier applied when fly boost is active.");
    if (load) {
      flyBoostAmount = p.getDouble(4.0);
    } else {
      p.set(flyBoostAmount);
    }

    p = config.get(MOD_ID, "hudColor", hudColor,
        "Text color of the HUD indicator (e.g. White, Red, Green, Aqua, Yellow, Gold).");
    if (load) {
      hudColor = p.getString();
    } else {
      p.set(hudColor);
    }

    StatusLabels.sync(config, load);

    config.save();
  }
}
