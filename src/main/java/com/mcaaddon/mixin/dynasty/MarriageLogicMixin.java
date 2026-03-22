package com.mcaaddon.mixin.dynasty;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtElement;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mixin(VillagerEntity.class)
public class MarriageLogicMixin {
    @Unique
    private List<UUID> spouses = new ArrayList<>();

    @Inject(method = "tick", at = @At("HEAD"))
    public void onTick(CallbackInfo ci) {
        // Here we would sync and check for MCA marriage logic.
        // For instance, overriding the `getSpouseUUID` with our `spouses` list.
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void onWriteNbt(NbtCompound nbt, CallbackInfo ci) {
        if (!spouses.isEmpty()) {
            NbtList spouseList = new NbtList();
            for (UUID uuid : spouses) {
                NbtCompound spouseNbt = new NbtCompound();
                spouseNbt.putUuid("UUID", uuid);
                spouseList.add(spouseNbt);
            }
            nbt.put("MCASpouses", spouseList);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void onReadNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("MCASpouses")) {
            NbtList spouseList = nbt.getList("MCASpouses", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < spouseList.size(); i++) {
                NbtCompound spouseNbt = spouseList.getCompound(i);
                spouses.add(spouseNbt.getUuid("UUID"));
            }
        }
    }
}
