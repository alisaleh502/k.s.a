package com.mcaaddon.mixin.rpg;

import com.mcaaddon.rpg.SkillAccessor;
import com.mcaaddon.rpg.VillagerSkills;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public class VillagerEntityDataMixin implements SkillAccessor {

    @Unique
    private VillagerSkills skills = new VillagerSkills();

    @Override
    public VillagerSkills getSkills() {
        return skills;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void onWriteNbt(NbtCompound nbt, CallbackInfo ci) {
        skills.writeNbt(nbt);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void onReadNbt(NbtCompound nbt, CallbackInfo ci) {
        skills.readNbt(nbt);
    }

    // In a full MCA injection, we'd hook into the child growth or birth method
    // For Vanilla Villager, we could hook into setBaby() or ageUp() to trigger inheritance
    // (We would find the parents within the village data or breed event)
}
