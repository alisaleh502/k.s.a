package com.mcaaddon.entity.ai;

import com.mcaaddon.block.BlueprintBlockEntity;
import com.mcaaddon.blueprint.Blueprint;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import net.minecraft.entity.passive.VillagerEntity;
// MCA imports would go here once we inject them.
// We'll use VillagerEntity for now as a base stand-in if MCA's villager extends it or we can just adapt later.
// Note: MCA Villagers are EntityVillagerMCA. Since we don't have the deobfuscated dev environment of MCA perfectly set up
// for autocomplete, we will code against the vanilla entity type and then adapt as necessary with Mixins.

import java.util.EnumSet;
import java.util.Map;

public class BlueprintBuilderTask extends Goal {
    // This is a simplified version of what would be integrated into MCA's AI system.
    private final VillagerEntity villager;
    private BlueprintBlockEntity currentBlueprint;
    private BlockPos targetBlockPos;
    private BlockState targetBlockState;
    private int buildDelay = 0;

    public BlueprintBuilderTask(VillagerEntity villager) {
        this.villager = villager;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        // Logic to find a blueprint block if we don't have one and villager is jobless.
        // For MCA, this would check if they have no profession/task.
        if (villager.getVillagerData().getProfession() != net.minecraft.village.VillagerProfession.NONE) {
            return false;
        }

        if (currentBlueprint == null) {
            currentBlueprint = findBlueprint();
        }

        if (currentBlueprint != null) {
            return findNextBlockToBuild();
        }

        return false;
    }

    private BlueprintBlockEntity findBlueprint() {
        // Search in a radius for a blueprint block entity.
        BlockPos pos = villager.getBlockPos();
        int radius = 10;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos searchPos = pos.add(x, y, z);
                    if (villager.getWorld().getBlockEntity(searchPos) instanceof BlueprintBlockEntity blueprintEntity) {
                        if (blueprintEntity.getBlueprint() != null && !isBlueprintComplete(blueprintEntity.getBlueprint(), searchPos)) {
                            return blueprintEntity;
                        }
                    }
                }
            }
        }
        return null;
    }

    private boolean isBlueprintComplete(Blueprint blueprint, BlockPos origin) {
         for (Map.Entry<BlockPos, BlockState> entry : blueprint.getBlocks().entrySet()) {
             BlockPos worldPos = origin.add(entry.getKey());
             if (villager.getWorld().getBlockState(worldPos) != entry.getValue()) {
                 return false;
             }
         }
         return true;
    }

    private boolean findNextBlockToBuild() {
        Blueprint blueprint = currentBlueprint.getBlueprint();
        BlockPos origin = currentBlueprint.getPos();

        for (Map.Entry<BlockPos, BlockState> entry : blueprint.getBlocks().entrySet()) {
            BlockPos worldPos = origin.add(entry.getKey());
            if (villager.getWorld().getBlockState(worldPos) != entry.getValue()) {
                this.targetBlockPos = worldPos;
                this.targetBlockState = entry.getValue();
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.buildDelay = 20; // 1 second delay between blocks
        villager.getNavigation().startMovingTo(targetBlockPos.getX(), targetBlockPos.getY(), targetBlockPos.getZ(), 0.6);
    }

    @Override
    public void tick() {
        if (targetBlockPos == null) return;

        if (villager.squaredDistanceTo(targetBlockPos.getX(), targetBlockPos.getY(), targetBlockPos.getZ()) < 4.0) {
            villager.getLookControl().lookAt(targetBlockPos.getX(), targetBlockPos.getY(), targetBlockPos.getZ());
            if (buildDelay > 0) {
                buildDelay--;
            } else {
                // Check if we have materials in the adjacent "Family Chest"
                // Simplified: Just place it for now.
                villager.getWorld().setBlockState(targetBlockPos, targetBlockState);

                // Reset for next block
                targetBlockPos = null;
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return targetBlockPos != null || findNextBlockToBuild();
    }

    @Override
    public void stop() {
        targetBlockPos = null;
    }
}
