package dev.nitrohell.togglesprint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.potion.Potion;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.ResourceLocation;

import api.player.client.ClientPlayerAPI;
import api.player.client.ClientPlayerBase;

public class SprintPlayerBase extends ClientPlayerBase {

  private final Minecraft mc = Minecraft.getMinecraft();
  private final GameSettings keys = mc.gameSettings;
  private final MovementController ctrl = new MovementController();

  public SprintPlayerBase(ClientPlayerAPI api) {
    super(api);
  }

  public static void register() {
    ClientPlayerAPI.register(ToggleSprintMod.MOD_ID, SprintPlayerBase.class);
  }

  public void onLivingUpdate() {
    if (player.sprintingTicksLeft > 0) {
      if (--player.sprintingTicksLeft == 0) {
        player.setSprinting(false);
      }
    }

    if (playerAPI.getSprintToggleTimerField() > 0) {
      playerAPI.setSprintToggleTimerField(playerAPI.getSprintToggleTimerField() - 1);
    }

    if (mc.playerController.enableEverythingIsScrewedUpMode()) {
      player.posX = player.posZ = 0.5D;
      player.posX = 0.0D;
      player.posZ = 0.0D;
      player.rotationYaw = (float) player.ticksExisted / 12.0F;
      player.rotationPitch = 10.0F;
      player.posY = 68.5D;
    } else {
      tickPortal();

      boolean wasJumping = player.movementInput.jump;
      boolean wasMovingFwd = player.movementInput.moveForward >= 0.8F;

      ctrl.update(mc, (MovementInputFromOptions) player.movementInput, player);

      if (player.isUsingItem() && !player.isRiding()) {
        player.movementInput.moveStrafe *= 0.2F;
        player.movementInput.moveForward *= 0.2F;
        playerAPI.setSprintToggleTimerField(0);
      }

      if (player.movementInput.sneak && player.ySize < 0.2F) {
        player.ySize = 0.2F;
      }

      pushOutOfBlocks();

      tickSprint(wasMovingFwd);
      tickFlyBoost();
      tickFlyToggle(wasJumping);
      tickFlyGravity();
      tickHorseJump(wasJumping);

      playerAPI.superOnLivingUpdate();

      if (player.onGround && player.capabilities.isFlying) {
        player.capabilities.isFlying = false;
        player.sendPlayerAbilities();
      }
    }
  }

  private void tickPortal() {
    player.prevTimeInPortal = player.timeInPortal;

    if (playerAPI.getInPortalField()) {
      if (mc.currentScreen != null) {
        mc.displayGuiScreen((GuiScreen) null);
      }
      if (player.timeInPortal == 0.0F) {
        mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(
            new ResourceLocation("portal.trigger"),
            player.getRNG().nextFloat() * 0.4F + 0.8F));
      }
      player.timeInPortal = Math.min(player.timeInPortal + 0.0125F, 1.0F);
      playerAPI.setInPortalField(false);
    } else if (player.isPotionActive(Potion.confusion)
        && player.getActivePotionEffect(Potion.confusion).getDuration() > 60) {
      player.timeInPortal = Math.min(player.timeInPortal + 0.006666667F, 1.0F);
    } else {
      player.timeInPortal = Math.max(player.timeInPortal - 0.05F, 0.0F);
    }

    if (player.timeUntilPortal > 0) {
      --player.timeUntilPortal;
    }
  }

  private void pushOutOfBlocks() {
    double hw = player.width * 0.35D;
    double by = player.boundingBox.minY + 0.5D;
    playerAPI.localPushOutOfBlocks(player.posX - hw, by, player.posZ + hw);
    playerAPI.localPushOutOfBlocks(player.posX - hw, by, player.posZ - hw);
    playerAPI.localPushOutOfBlocks(player.posX + hw, by, player.posZ - hw);
    playerAPI.localPushOutOfBlocks(player.posX + hw, by, player.posZ + hw);
  }

  private void tickSprint(boolean wasMovingFwd) {
    boolean sprintDisabled = !ToggleSprintMod.toggleSprint;
    boolean canDoubleTap = ToggleSprintMod.doubleTap;
    boolean enoughFood = player.getFoodStats().getFoodLevel() > 6.0F
        || player.capabilities.isFlying;
    float minSpeed = 0.8F;
    boolean movingFwd = player.movementInput.moveForward >= minSpeed;

    if (ToggleSprintMod.sprintWasDisabled) {
      player.setSprinting(false);
      ctrl.resetSprint(false);
      ToggleSprintMod.sprintWasDisabled = false;
    }

    if (sprintDisabled) {
      if (canDoubleTap && player.onGround && !wasMovingFwd && movingFwd
          && !player.isSprinting() && enoughFood
          && !player.isUsingItem() && !player.isPotionActive(Potion.blindness)) {
        if (playerAPI.getSprintToggleTimerField() <= 0 && !keys.keyBindSprint.getIsKeyPressed()) {
          playerAPI.setSprintToggleTimerField(7);
        } else {
          player.setSprinting(true);
          ctrl.resetSprint(false);
        }
      }
      if (!player.isSprinting() && movingFwd && enoughFood
          && !player.isUsingItem() && !player.isPotionActive(Potion.blindness)
          && keys.keyBindSprint.getIsKeyPressed()) {
        player.setSprinting(true);
        ctrl.resetSprint(false);
      }
    } else {
      if (enoughFood && !player.isUsingItem() && !player.isPotionActive(Potion.blindness)
          && !ctrl.sprintHeldRelease) {
        if (!canDoubleTap || !player.isSprinting()) {
          player.setSprinting(ctrl.sprintToggled);
        }
      }

      if (canDoubleTap && !ctrl.sprintToggled && player.onGround && !wasMovingFwd && movingFwd
          && !player.isSprinting() && enoughFood
          && !player.isUsingItem() && !player.isPotionActive(Potion.blindness)) {
        if (playerAPI.getSprintToggleTimerField() == 0) {
          playerAPI.setSprintToggleTimerField(7);
        } else {
          player.setSprinting(true);
          ctrl.sprintToggled = true;
          ctrl.sprintDoubleTap = true;
          playerAPI.setSprintToggleTimerField(0);
        }
      }
    }

    if (player.isSprinting() && (player.movementInput.moveForward < minSpeed
        || player.isCollidedHorizontally || !enoughFood)) {
      player.setSprinting(false);
      if (ctrl.sprintHeldRelease || sprintDisabled || ctrl.sprintDoubleTap
          || player.capabilities.isFlying || player.isRiding()) {
        ctrl.resetSprint(false);
      }
    }
  }

  private void tickFlyBoost() {
    if (ToggleSprintMod.flyBoost && player.capabilities.isFlying
        && keys.keyBindSprint.getIsKeyPressed()
        && player.capabilities.isCreativeMode) {
      float boost = (float) ToggleSprintMod.flyBoostAmount;
      player.capabilities.setFlySpeed(0.05F * boost);
      if (player.movementInput.sneak) {
        player.motionY -= 0.15D * boost;
      }
      if (player.movementInput.jump) {
        player.motionY += 0.15D * boost;
      }
    } else if (player.capabilities.getFlySpeed() != 0.05F) {
      player.capabilities.setFlySpeed(0.05F);
    }
  }

  private void tickFlyToggle(boolean wasJumping) {
    if (player.capabilities.allowFlying && !wasJumping && player.movementInput.jump) {
      if (playerAPI.getFlyToggleTimerField() == 0) {
        playerAPI.setFlyToggleTimerField(7);
      } else {
        player.capabilities.isFlying = !player.capabilities.isFlying;
        player.sendPlayerAbilities();
        playerAPI.setFlyToggleTimerField(0);
      }
    }
  }

  private void tickFlyGravity() {
    if (player.capabilities.isFlying) {
      if (player.movementInput.sneak) {
        player.motionY -= 0.15D;
      }
      if (player.movementInput.jump) {
        player.motionY += 0.15D;
      }
    }
  }

  private void tickHorseJump(boolean wasJumping) {
    if (!player.isRidingHorse()) {
      playerAPI.setHorseJumpPowerField(0.0F);
      return;
    }

    int counter = playerAPI.getHorseJumpPowerCounterField();

    if (counter < 0) {
      if (++counter == 0) {
        playerAPI.setHorseJumpPowerField(0.0F);
      }
      playerAPI.setHorseJumpPowerCounterField(counter);
    }

    boolean jumping = player.movementInput.jump;

    if (wasJumping && !jumping) {
      playerAPI.setHorseJumpPowerCounterField(-10);
      ((EntityClientPlayerMP) player).sendQueue.addToSendQueue(
          new C0BPacketEntityAction(player, 6, (int) (player.getHorseJumpPower() * 100.0F)));
    } else if (!wasJumping && jumping) {
      playerAPI.setHorseJumpPowerCounterField(0);
      playerAPI.setHorseJumpPowerField(0.0F);
    } else if (wasJumping) {
      counter = playerAPI.getHorseJumpPowerCounterField() + 1;
      playerAPI.setHorseJumpPowerCounterField(counter);
      float power = counter < 10
          ? counter * 0.1F
          : 0.8F + 2.0F / (float) (counter - 9) * 0.1F;
      playerAPI.setHorseJumpPowerField(power);
    }
  }
}
