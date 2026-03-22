package com.mcaaddon;

import com.mcaaddon.block.ModBlocks;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McaAddon implements ModInitializer {
	public static final String MOD_ID = "mcaaddon";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.registerModBlocks();
		LOGGER.info("MCA Addon initialized.");
	}
}
