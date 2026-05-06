package io.github.mshq0;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class HideNames implements ModInitializer {
	public static final String MOD_ID = "hidenames";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final GameRule<Boolean> HIDE_NAMES_BOOLEAN_GAMERULE = GameRuleBuilder
			.forBoolean(false)
			.category(GameRuleCategory.PLAYER)
			.buildAndRegister(Identifier.fromNamespaceAndPath(MOD_ID, "hide_names"));

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register((server) -> {
			if (setup(server)) {
				LOGGER.info("hideNames is ready!");
			}
		});

		ServerPlayerEvents.JOIN.register((serverPlayer) -> {
			ServerLevel level = serverPlayer.level();
			boolean hideNamesEnabled = level.getGameRules().get(HIDE_NAMES_BOOLEAN_GAMERULE);

			Scoreboard scoreboard = level.getScoreboard();
			PlayerTeam team = scoreboard.getPlayerTeam("hidden");

			if (team == null) {
				setup(level.getServer());
				return;
			}

			if (hideNamesEnabled) {
				scoreboard.addPlayerToTeam(
						serverPlayer.getScoreboardName(),
						team
				);
			} else {
				if (serverPlayer.getTeam() == team) {
					scoreboard.removePlayerFromTeam(
							serverPlayer.getScoreboardName(),
							team
					);
				}
			}
		});

		GameRuleEvents.changeCallback(HIDE_NAMES_BOOLEAN_GAMERULE).register((value, server) -> {
			Scoreboard scoreboard = server.getScoreboard();
			PlayerTeam team = scoreboard.getPlayerTeam("hidden");

			if (team == null) {
				setup(server);
				return;
			}

			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (value) {
					scoreboard.addPlayerToTeam(
							player.getScoreboardName(),
							team
					);
				} else {
                    if (player.getTeam() == team) {
						scoreboard.removePlayerFromTeam(
								player.getScoreboardName(),
								team
						);
					}
				}
			}
		});
	}

	private boolean setup(MinecraftServer server) {
		Scoreboard scoreboard = server.getScoreboard();
		if (scoreboard.getPlayerTeam("hidden") != null) return true;

		try {
			PlayerTeam team = scoreboard.addPlayerTeam("hidden");
			team.setNameTagVisibility(
					Team.Visibility.NEVER
			);

			return true;

		} catch (Exception e) {
			LOGGER.error(e.getMessage());
			return false;
		}
	}
}