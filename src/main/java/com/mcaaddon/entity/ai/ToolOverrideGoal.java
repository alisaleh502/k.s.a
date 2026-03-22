package com.mcaaddon.entity.ai;

import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.passive.VillagerEntity;

import java.util.EnumSet;

public class ToolOverrideGoal extends Goal {
    private final VillagerEntity villager;
    private BlockPos targetBlock;
    private int actionTimer = 0;
    private Chores currentChore = Chores.NONE;

    private enum Chores {
        NONE, CHOPPING, MINING
    }

    public ToolOverrideGoal(VillagerEntity villager) {
        this.villager = villager;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        ItemStack heldItem = villager.getMainHandStack();

        if (heldItem.isEmpty()) {
            return false;
        }

        if (heldItem.getItem() instanceof AxeItem) {
            this.currentChore = Chores.CHOPPING;
            return findLog();
        } else if (heldItem.getItem() instanceof PickaxeItem) {
            this.currentChore = Chores.MINING;
            return findOre();
        }

        return false;
    }

    private boolean findLog() {
        // Search for logs near leaves
        BlockPos pos = villager.getBlockPos();
        int radius = 10;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -3; y <= 5; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = pos.add(x, y, z);
                    BlockState state = villager.getWorld().getBlockState(checkPos);

                    if (state.isIn(BlockTags.LOGS) && isNearLeaves(checkPos)) {
                        this.targetBlock = checkPos;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isNearLeaves(BlockPos logPos) {
        int radius = 4;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = logPos.add(x, y, z);
                    if (villager.getWorld().getBlockState(checkPos).isIn(BlockTags.LEAVES)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean findOre() {
        // Simplistic cave search logic
        BlockPos pos = villager.getBlockPos();
        if (pos.getY() > 50) return false; // Needs to be lower down roughly

        int radius = 8;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = pos.add(x, y, z);
                    BlockState state = villager.getWorld().getBlockState(checkPos);

                    // Minecraft vanilla ore tag isn't strictly defined for all ores, using coal as example
                    if (state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.IRON_ORES) || state.isIn(BlockTags.GOLD_ORES) || state.isIn(BlockTags.DIAMOND_ORES)) {
                        this.targetBlock = checkPos;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void start() {
        villager.getNavigation().startMovingTo(targetBlock.getX(), targetBlock.getY(), targetBlock.getZ(), 0.6);
        this.actionTimer = 40; // 2 seconds to perform action
    }

    @Override
    public void tick() {
        if (targetBlock == null) return;

        villager.getLookControl().lookAt(targetBlock.getX(), targetBlock.getY(), targetBlock.getZ());

        if (villager.squaredDistanceTo(targetBlock.getX(), targetBlock.getY(), targetBlock.getZ()) < 4.0) {
            if (actionTimer > 0) {
                actionTimer--;
                villager.swingHand(Hand.MAIN_HAND);
            } else {
                // Break block
                villager.getWorld().breakBlock(targetBlock, true, villager);

                // Then try to find the next one
                if (currentChore == Chores.CHOPPING) {
                    if (!findLog()) targetBlock = null;
                } else if (currentChore == Chores.MINING) {
                    if (!findOre()) targetBlock = null;
                }

                actionTimer = 40;
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        if (villager.getMainHandStack().isEmpty()) return false;
        return targetBlock != null || canStart();
    }

    @Override
    public void stop() {
        targetBlock = null;
        currentChore = Chores.NONE;
    }
}
