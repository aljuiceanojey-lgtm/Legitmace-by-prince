package com.example.macelegit;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MaceLogic {
    private static int previousSlot = -1;
    private static int elytraCooldown = 0;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;
        if (elytraCooldown > 0) elytraCooldown--;

        if (!Config.maceLegit) {
            restoreSlot(p);
            return;
        }

        boolean flyingDown = p.isGliding() && p.getVelocity().y < -0.2;
        LivingEntity target = flyingDown ? findTarget(mc, p) : null;

        if (target == null) {
            restoreSlot(p);
            return;
        }

        // 1. swap to mace
        int mace = findHotbar(p, Items.MACE);
        if (mace == -1) return;
        if (p.getInventory().getSelectedSlot() != mace) {
            previousSlot = p.getInventory().getSelectedSlot();
            p.getInventory().setSelectedSlot(mace);
        }

        // 2. aim
        aimAt(p, target);

        // 3. hit
        if (p.distanceTo(target) <= Config.reach && p.getAttackCooldownProgress(0.5f) >= 0.95f) {
            mc.interactionManager.attackEntity(p, target);
            p.swingHand(Hand.MAIN_HAND);

            // 4. swap back + re-equip elytra
            restoreSlot(p);
            equipElytraIfNeeded(mc, p);
        }
    }

    private static LivingEntity findTarget(MinecraftClient mc, ClientPlayerEntity p) {
        LivingEntity best = null;
        double bestDist = Config.range * Config.range;

        for (Entity e : mc.world.getEntities()) {
            if (e == p || !(e instanceof LivingEntity le) || !le.isAlive()) continue;

            boolean isPlayer = e instanceof PlayerEntity;
            if (isPlayer && !Config.players) continue;
            if (!isPlayer && (!Config.mobs || !(e instanceof Monster))) continue;
            if (isPlayer && ((PlayerEntity) e).isSpectator()) continue;

            double d = p.squaredDistanceTo(e);
            if (d < bestDist) {
                bestDist = d;
                best = le;
            }
        }
        return best;
    }

    private static void aimAt(ClientPlayerEntity p, LivingEntity t) {
        Vec3d from = p.getEyePos();
        Vec3d to = t.getPos().add(0, t.getHeight() * 0.5, 0);
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double flat = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90f;
        float targetPitch = (float) -(MathHelper.atan2(dy, flat) * 180.0 / Math.PI);

        float yawDiff = MathHelper.wrapDegrees(targetYaw - p.getYaw());
        float pitchDiff = targetPitch - p.getPitch();

        p.setYaw(p.getYaw() + MathHelper.clamp(yawDiff, -Config.rotSpeed, Config.rotSpeed));
        p.setPitch(MathHelper.clamp(
                p.getPitch() + MathHelper.clamp(pitchDiff, -Config.rotSpeed, Config.rotSpeed), -90f, 90f));
    }

    private static int findHotbar(ClientPlayerEntity p, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    private static void restoreSlot(ClientPlayerEntity p) {
        if (previousSlot != -1) {
            p.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }

    private static void equipElytraIfNeeded(MinecraftClient mc, ClientPlayerEntity p) {
        if (elytraCooldown > 0) return;
        if (p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return;

        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                int slot = i < 9 ? 36 + i : i; // inventory index -> screen slot
                int syncId = p.playerScreenHandler.syncId;
                mc.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.PICKUP, p);
                mc.interactionManager.clickSlot(syncId, 6, 0, SlotActionType.PICKUP, p); // chest slot
                mc.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.PICKUP, p);
                elytraCooldown = 20;
                return;
            }
        }
    }
}
