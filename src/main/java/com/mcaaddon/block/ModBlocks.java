package com.mcaaddon.block;

import com.mcaaddon.McaAddon;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block BLUEPRINT_BLOCK = registerBlock("blueprint_block",
            new BlueprintBlock(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS)));

    public static final BlockEntityType<BlueprintBlockEntity> BLUEPRINT_BLOCK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(McaAddon.MOD_ID, "blueprint_block_entity"),
            FabricBlockEntityTypeBuilder.create(BlueprintBlockEntity::new, BLUEPRINT_BLOCK).build()
    );

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, new Identifier(McaAddon.MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, new Identifier(McaAddon.MOD_ID, name),
                new BlockItem(block, new FabricItemSettings()));
    }

    public static void registerModBlocks() {
        McaAddon.LOGGER.info("Registering ModBlocks for " + McaAddon.MOD_ID);
    }
}
