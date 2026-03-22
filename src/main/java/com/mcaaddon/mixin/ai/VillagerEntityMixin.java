package com.mcaaddon.mixin.ai;

import com.mcaaddon.entity.ai.ToolOverrideGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin extends MobEntity {

    protected VillagerEntityMixin(EntityType<? extends MobEntity> entityType, World world) {
        super(entityType, world);
    }

    // We can't easily find a clean initGoals equivalent in VillagerEntity because they use Brains,
    // but MCA entities often extend standard mob goals or use a specific initialize method.
    // For the sake of the exercise, we'll hook into initialization or the constructor
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityType;Lnet/minecraft/world/World;)V", at = @At("TAIL"))
    private void onInit(EntityType<? extends VillagerEntity> entityType, World world, CallbackInfo ci) {
        // Adding it to goalSelector, even though vanilla villagers primarily use brain tasks.
        // MCA overrides this with its own task managers which we would hook into normally.
        this.goalSelector.add(1, new ToolOverrideGoal((VillagerEntity) (Object) this));
        this.goalSelector.add(2, new com.mcaaddon.entity.ai.TacticalFormationGoal((VillagerEntity) (Object) this));
    }
}
