package com.mcaaddon.blueprint;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

public class Blueprint {
    private final Map<BlockPos, BlockState> blocks = new HashMap<>();
    private BlockPos dimensions = BlockPos.ORIGIN;

    public void setDimensions(BlockPos dimensions) {
        this.dimensions = dimensions;
    }

    public BlockPos getDimensions() {
        return dimensions;
    }

    public void addBlock(BlockPos pos, BlockState state) {
        blocks.put(pos, state);
    }

    public Map<BlockPos, BlockState> getBlocks() {
        return blocks;
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putInt("sizeX", dimensions.getX());
        nbt.putInt("sizeY", dimensions.getY());
        nbt.putInt("sizeZ", dimensions.getZ());

        NbtList blocksList = new NbtList();
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            NbtCompound blockNbt = new NbtCompound();
            BlockPos pos = entry.getKey();
            blockNbt.putInt("x", pos.getX());
            blockNbt.putInt("y", pos.getY());
            blockNbt.putInt("z", pos.getZ());
            Identifier id = Registries.BLOCK.getId(entry.getValue().getBlock());
            blockNbt.putString("state", id.toString());
            blocksList.add(blockNbt);
        }
        nbt.put("blocks", blocksList);
        return nbt;
    }

    public static Blueprint readNbt(NbtCompound nbt) {
        Blueprint blueprint = new Blueprint();
        blueprint.setDimensions(new BlockPos(nbt.getInt("sizeX"), nbt.getInt("sizeY"), nbt.getInt("sizeZ")));

        NbtList blocksList = nbt.getList("blocks", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < blocksList.size(); i++) {
            NbtCompound blockNbt = blocksList.getCompound(i);
            BlockPos pos = new BlockPos(blockNbt.getInt("x"), blockNbt.getInt("y"), blockNbt.getInt("z"));
            Identifier id = new Identifier(blockNbt.getString("state"));
            BlockState state = Registries.BLOCK.get(id).getDefaultState();
            blueprint.addBlock(pos, state);
        }
        return blueprint;
    }
}
