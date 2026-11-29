package dev.nitrohell.togglesprint;

import java.util.EnumMap;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class StatusLabels {

  private static final Map<StatusType, String> labels =
      new EnumMap<StatusType, String>(StatusType.class);

  static {
    resetDefaults();
  }

  public static String get(StatusType type) {
    String val = labels.get(type);
    return (val != null && !val.isEmpty()) ? val : type.defaultValue;
  }

  public static void set(StatusType type, String value) {
    if (value == null || value.trim().isEmpty()) {
      labels.put(type, type.defaultValue);
    } else {
      labels.put(type, value.trim());
    }
  }

  public static void resetDefaults() {
    for (StatusType type : StatusType.values()) {
      labels.put(type, type.defaultValue);
    }
  }

  public static void sync(Configuration config, boolean load) {
    String category = "hud_labels";

    for (StatusType type : StatusType.values()) {
      Property p = config.get(category, type.configKey, type.defaultValue,
          "HUD label for: " + type.displayName);

      if (load) {
        labels.put(type, p.getString());
      } else {
        p.set(get(type));
      }
    }
  }
}
