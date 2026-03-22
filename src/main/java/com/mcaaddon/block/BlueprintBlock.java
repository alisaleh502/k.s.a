package com.mcaaddon.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class BlueprintBlock extends Block implements BlockEntityProvider {

    public BlueprintBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        // We will need to register a BlockEntityType for this
        return new BlueprintBlockEntity(pos, state);
    }
}
