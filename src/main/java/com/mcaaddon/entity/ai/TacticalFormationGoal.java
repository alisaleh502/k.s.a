package com.mcaaddon.entity.ai;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

public class TacticalFormationGoal extends Goal {
    private final VillagerEntity villager;
    private PlayerEntity leader; // The player to protect
    private LivingEntity target;
    private int formationCheckDelay = 0;

    public TacticalFormationGoal(VillagerEntity villager) {
        this.villager = villager;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        // Simplified check: assume villager has a designated leader or family member.
        // For MCA, we would query the family network.
        this.leader = findNearestPlayer();
        if (this.leader == null) return false;

        // Start if the leader is attacking or being attacked.
        this.target = this.leader.getAttacker() != null ? this.leader.getAttacker() : this.leader.getAttacking();
        return this.target != null && this.target.isAlive();
    }

    private PlayerEntity findNearestPlayer() {
        return villager.getWorld().getClosestPlayer(villager, 32.0);
    }

    @Override
    public void start() {
        formationCheckDelay = 0;
    }

    @Override
    public void tick() {
        if (leader == null || target == null || !target.isAlive()) return;

        villager.getLookControl().lookAt(target, 30.0F, 30.0F);

        if (--formationCheckDelay <= 0) {
            formationCheckDelay = 10;
            ItemStack weapon = villager.getMainHandStack();

            if (isMelee(weapon)) {
                performMeleeFormation();
            } else if (isRanged(weapon)) {
                performRangedFormation();
            }
        }
    }

    private boolean isMelee(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem;
    }

    private boolean isRanged(ItemStack stack) {
        return stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem;
    }

    private void performMeleeFormation() {
        // Stay within 2-3 blocks of the player and attack mobs that get close
        double distanceToLeader = villager.squaredDistanceTo(leader);

        if (distanceToLeader > 9.0) { // More than 3 blocks away
            villager.getNavigation().startMovingTo(leader, 1.2);
        } else {
            // Defend! Intercept mobs getting close to the leader.
            if (villager.squaredDistanceTo(target) < 16.0) { // Within 4 blocks
                villager.getNavigation().startMovingTo(target, 1.2);
                if (villager.squaredDistanceTo(target) <= 4.0) {
                    villager.tryAttack(target);
                }
            } else {
                // If target is far, stick with the leader.
                villager.getNavigation().stop();
            }
        }
    }

    private void performRangedFormation() {
        // Retreat to about 10 blocks away from the target
        double distanceToTarget = villager.squaredDistanceTo(target);

        if (distanceToTarget < 64.0) { // Less than 8 blocks
            // Need to retreat. We find a point directly away from the target.
            Vec3d retreatDir = villager.getPos().subtract(target.getPos()).normalize().multiply(10.0);
            Vec3d targetPos = villager.getPos().add(retreatDir);
            villager.getNavigation().startMovingTo(targetPos.x, targetPos.y, targetPos.z, 1.0);
        } else if (distanceToTarget > 144.0) { // More than 12 blocks
            // Too far, move closer
            villager.getNavigation().startMovingTo(target, 1.0);
        } else {
            // Optimal distance (8-12 blocks). Maintain LOS and fire.
            // Simplified line of sight check
            if (villager.getVisibilityCache().canSee(target)) {
                villager.getNavigation().stop();
                // We would normally delegate to RangedBowAttackGoal here or fire manually
                // villager.shootAt(target, 1.0f);
            } else {
                // Move around to find LOS
                villager.getNavigation().startMovingTo(leader, 1.0);
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return canStart();
    }

    @Override
    public void stop() {
        this.leader = null;
        this.target = null;
        villager.getNavigation().stop();
    }
}
