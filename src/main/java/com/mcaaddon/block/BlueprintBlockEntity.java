package com.mcaaddon.block;

import com.mcaaddon.blueprint.Blueprint;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

public class BlueprintBlockEntity extends BlockEntity {
    private Blueprint blueprint;

    public BlueprintBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BLUEPRINT_BLOCK_ENTITY, pos, state);
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
        markDirty();
    }

    public Blueprint getBlueprint() {
        return blueprint;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Blueprint")) {
            this.blueprint = Blueprint.readNbt(nbt.getCompound("Blueprint"));
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.blueprint != null) {
            NbtCompound blueprintNbt = new NbtCompound();
            this.blueprint.writeNbt(blueprintNbt);
            nbt.put("Blueprint", blueprintNbt);
        }
    }
}
