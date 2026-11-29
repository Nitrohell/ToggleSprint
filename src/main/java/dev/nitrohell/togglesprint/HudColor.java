package dev.nitrohell.togglesprint;

public enum HudColor {
  WHITE("White", 0xFFFFFF, 'f'),
  RED("Red", 0xFF5555, 'c'),
  DARK_RED("Dark Red", 0xAA0000, '4'),
  GOLD("Gold", 0xFFAA00, '6'),
  YELLOW("Yellow", 0xFFFF55, 'e'),
  GREEN("Green", 0x55FF55, 'a'),
  DARK_GREEN("Dark Green", 0x00AA00, '2'),
  AQUA("Aqua", 0x55FFFF, 'b'),
  DARK_AQUA("Dark Aqua", 0x00AAAA, '3'),
  BLUE("Blue", 0x5555FF, '9'),
  DARK_BLUE("Dark Blue", 0x0000AA, '1'),
  LIGHT_PURPLE("Pink", 0xFF55FF, 'd'),
  DARK_PURPLE("Purple", 0xAA00AA, '5'),
  GRAY("Gray", 0xAAAAAA, '7'),
  DARK_GRAY("Dark Gray", 0x555555, '8');

  public final String name;
  public final int rgb;
  public final char code;

  HudColor(String name, int rgb, char code) {
    this.name = name;
    this.rgb = rgb;
    this.code = code;
  }

  public String getFormattedName() {
    return "§" + code + name;
  }

  public static HudColor fromName(String name) {
    if (name != null) {
      for (HudColor c : values()) {
        if (c.name.equalsIgnoreCase(name) || c.name().equalsIgnoreCase(name)) {
          return c;
        }
      }
    }
    return WHITE;
  }
}
