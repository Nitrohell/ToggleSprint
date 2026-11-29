package dev.nitrohell.togglesprint;

public enum StatusType {
  SPRINT_TOGGLED("sprintToggled", "Sprint (Toggled)", "[Sprinting (Toggled)]"),
  SPRINT_HELD("sprintHeld", "Sprint (Key Held)", "[Sprinting (Key Held)]"),
  SPRINT_VANILLA("sprintVanilla", "Sprint (Vanilla)", "[Sprinting (Vanilla)]"),
  SNEAK_TOGGLED("sneakToggled", "Sneak (Toggled)", "[Sneaking (Toggled)]"),
  SNEAK_HELD("sneakHeld", "Sneak (Key Held)", "[Sneaking (Key Held)]"),
  FLYING("flying", "Flying", "[Flying]"),
  FLYING_BOOST("flyingBoost", "Fly Boost (%s)", "[Flying (%sx boost)]"),
  RIDING("riding", "Riding", "[Riding]"),
  DESCENDING("descending", "Descending", "[Descending]"),
  DISMOUNTING("dismounting", "Dismounting", "[Dismounting]");

  public final String configKey;
  public final String displayName;
  public final String defaultValue;

  StatusType(String configKey, String displayName, String defaultValue) {
    this.configKey = configKey;
    this.displayName = displayName;
    this.defaultValue = defaultValue;
  }
}
