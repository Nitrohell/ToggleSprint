package dev.nitrohell.togglesprint;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MovementInputFromOptions;

public class MovementController {

  public boolean sprintToggled = false;
  public boolean sprintHeldRelease = false;
  public boolean sprintDoubleTap = false;

  private boolean sneakHandled = false;
  private boolean sprintHandled = false;
  private long sneakPressedAt;
  private long sprintPressedAt;
  private boolean wasRiding;

  public void update(Minecraft mc, MovementInputFromOptions input, EntityPlayerSP player) {
    input.moveStrafe = 0.0F;
    input.moveForward = 0.0F;

    GameSettings keys = mc.gameSettings;

    if (keys.keyBindForward.getIsKeyPressed()) {
      ++input.moveForward;
    }
    if (keys.keyBindBack.getIsKeyPressed()) {
      --input.moveForward;
    }
    if (keys.keyBindLeft.getIsKeyPressed()) {
      ++input.moveStrafe;
    }
    if (keys.keyBindRight.getIsKeyPressed()) {
      --input.moveStrafe;
    }

    input.jump = keys.keyBindJump.getIsKeyPressed();

    updateSneak(keys, input, player);

    if (input.sneak) {
      input.moveStrafe *= 0.3F;
      input.moveForward *= 0.3F;
    }

    updateSprint(keys, input, player);
    updateHud(keys, input, player);
  }

  private void updateSneak(
      GameSettings keys, MovementInputFromOptions input, EntityPlayerSP player) {
    if (!ToggleSprintMod.toggleSneak) {
      input.sneak = keys.keyBindSneak.getIsKeyPressed();
      return;
    }

    boolean keyDown = keys.keyBindSneak.getIsKeyPressed();

    if (keyDown && !sneakHandled) {
      if (player.isRiding() || player.capabilities.isFlying) {
        input.sneak = true;
        wasRiding = player.isRiding();
      } else {
        input.sneak = !input.sneak;
      }
      sneakPressedAt = System.currentTimeMillis();
      sneakHandled = true;
    }

    if (!keyDown && sneakHandled) {
      if (player.capabilities.isFlying || wasRiding) {
        input.sneak = false;
        wasRiding = false;
      } else if (System.currentTimeMillis() - sneakPressedAt > 300L) {
        input.sneak = false;
      }
      sneakHandled = false;
    }
  }

  private void updateSprint(
      GameSettings keys, MovementInputFromOptions input, EntityPlayerSP player) {
    if (ToggleSprintMod.toggleSprint) {
      boolean enoughFood = player.getFoodStats().getFoodLevel() > 6.0F
          || player.capabilities.isFlying;
      boolean canSprint = !input.sneak && !player.isRiding()
          && !player.capabilities.isFlying && enoughFood;

      boolean keyDown = keys.keyBindSprint.getIsKeyPressed();

      if (canSprint && keyDown && !sprintHandled) {
        sprintToggled = !sprintToggled;
        sprintPressedAt = System.currentTimeMillis();
        sprintHandled = true;
        sprintHeldRelease = false;
      }

      if (canSprint && !keyDown && sprintHandled) {
        if (System.currentTimeMillis() - sprintPressedAt > 300L) {
          sprintHeldRelease = true;
        }
        sprintHandled = false;
      }
    }
  }

  public void resetSprint(boolean doubleTapped) {
    sprintToggled = false;
    sprintDoubleTap = doubleTapped;
    sprintHeldRelease = false;
  }

  private void updateHud(GameSettings keys, MovementInputFromOptions input, EntityPlayerSP player) {
    if (!ToggleSprintMod.showHud) {
      return;
    }

    StringBuilder sb = new StringBuilder();

    boolean flying = player.capabilities.isFlying;
    boolean riding = player.isRiding();
    boolean holdSneak = keys.keyBindSneak.getIsKeyPressed();
    boolean holdSprint = keys.keyBindSprint.getIsKeyPressed();

    if (flying) {
      if (ToggleSprintMod.flyBoost && holdSprint) {
        String pattern = StatusLabels.get(StatusType.FLYING_BOOST);
        String boostStr =
            String.format(Locale.ROOT, "%.2f", ToggleSprintMod.flyBoostAmount);
        String formatted;
        if (pattern.contains("%s")) {
          formatted = String.format(pattern, boostStr);
        } else if (pattern.contains("{boost}")) {
          formatted = pattern.replace("{boost}", boostStr);
        } else {
          formatted = pattern;
        }
        sb.append(formatted).append("  ");
      } else {
        sb.append(StatusLabels.get(StatusType.FLYING)).append("  ");
      }
    }

    if (riding) {
      sb.append(StatusLabels.get(StatusType.RIDING)).append("  ");
    }

    if (input.sneak) {
      if (flying) {
        sb.append(StatusLabels.get(StatusType.DESCENDING)).append("  ");
      } else if (riding) {
        sb.append(StatusLabels.get(StatusType.DISMOUNTING)).append("  ");
      } else if (holdSneak) {
        sb.append(StatusLabels.get(StatusType.SNEAK_HELD)).append("  ");
      } else {
        sb.append(StatusLabels.get(StatusType.SNEAK_TOGGLED)).append("  ");
      }
    } else if (sprintToggled && !flying && !riding) {
      if (holdSprint) {
        sb.append(StatusLabels.get(StatusType.SPRINT_HELD));
      } else if (sprintHeldRelease || !ToggleSprintMod.toggleSprint || sprintDoubleTap) {
        sb.append(StatusLabels.get(StatusType.SPRINT_VANILLA));
      } else {
        sb.append(StatusLabels.get(StatusType.SPRINT_TOGGLED));
      }
    }

    HudRenderer.setText(sb.toString());
  }
}
