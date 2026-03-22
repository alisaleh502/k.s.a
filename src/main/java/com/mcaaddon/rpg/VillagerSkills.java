package com.mcaaddon.rpg;

import net.minecraft.nbt.NbtCompound;

public class VillagerSkills {
    private int woodcuttingSpeed = 0;
    private int miningEfficiency = 0;
    private int combatDamage = 0;

    public int getWoodcuttingSpeed() {
        return woodcuttingSpeed;
    }

    public void incrementWoodcutting() {
        if (woodcuttingSpeed < 100) woodcuttingSpeed++;
    }

    public int getMiningEfficiency() {
        return miningEfficiency;
    }

    public void incrementMining() {
        if (miningEfficiency < 100) miningEfficiency++;
    }

    public int getCombatDamage() {
        return combatDamage;
    }

    public void incrementCombat() {
        if (combatDamage < 100) combatDamage++;
    }

    public void writeNbt(NbtCompound nbt) {
        NbtCompound skillsNbt = new NbtCompound();
        skillsNbt.putInt("WoodcuttingSpeed", woodcuttingSpeed);
        skillsNbt.putInt("MiningEfficiency", miningEfficiency);
        skillsNbt.putInt("CombatDamage", combatDamage);
        nbt.put("VillagerSkills", skillsNbt);
    }

    public void readNbt(NbtCompound nbt) {
        if (nbt.contains("VillagerSkills")) {
            NbtCompound skillsNbt = nbt.getCompound("VillagerSkills");
            this.woodcuttingSpeed = skillsNbt.getInt("WoodcuttingSpeed");
            this.miningEfficiency = skillsNbt.getInt("MiningEfficiency");
            this.combatDamage = skillsNbt.getInt("CombatDamage");
        }
    }

    public static VillagerSkills inherit(VillagerSkills parent1, VillagerSkills parent2) {
        VillagerSkills child = new VillagerSkills();
        // Calculate inherited percentage, e.g., 80% of average
        child.woodcuttingSpeed = (int) (((parent1.getWoodcuttingSpeed() + parent2.getWoodcuttingSpeed()) / 2.0) * 0.8);
        child.miningEfficiency = (int) (((parent1.getMiningEfficiency() + parent2.getMiningEfficiency()) / 2.0) * 0.8);
        child.combatDamage = (int) (((parent1.getCombatDamage() + parent2.getCombatDamage()) / 2.0) * 0.8);
        return child;
    }
}
