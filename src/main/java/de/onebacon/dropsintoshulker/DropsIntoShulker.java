package de.onebacon.dropsintoshulker;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DropsIntoShulker implements ModInitializer {
	public static final String MOD_ID = "drops-into-shulker";

	public static final Logger LOGGER = LoggerFactory.getLogger("DropsIntoShulker");

	@Override
	public void onInitialize() {
		DropsIntoShulkerConfig.load();

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (var player : server.getPlayerList().getPlayers()) {
				ShulkerNotificationManager.handleOffhandCheck(player);
			}
		});

		LOGGER.info("DropsIntoShulker loaded!");
	}
}
