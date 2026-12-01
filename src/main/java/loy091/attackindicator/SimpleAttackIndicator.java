package loy091.attackindicator;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SimpleAttackIndicator implements ModInitializer {
	public static final String MOD_ID = "attackindicator";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ADD THIS METHOD:
	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		LOGGER.info("Simple Attack Indicator initialized!");
	}
}