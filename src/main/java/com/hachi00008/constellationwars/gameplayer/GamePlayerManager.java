package com.hachi00008.constellationwars.gameplayer;


import com.hachi00008.constellationwars.ConstellationWars;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GamePlayerManager {
    private final ConstellationWars constellationWars;
    private final Map<UUID, GamePlayer> gamePlayers = new HashMap<>();

    public GamePlayerManager(ConstellationWars constellationWars) {
        this.constellationWars = constellationWars;
    }

    public GamePlayer getGamePlayer(Player player) {
        if (!gamePlayers.containsKey(player.getUniqueId())) {
            GamePlayer gamePlayer = new GamePlayer(constellationWars, player);

            gamePlayers.put(player.getUniqueId(), gamePlayer);
            return gamePlayer;
        }

        return gamePlayers.get(player.getUniqueId());
    }

    public Map<UUID, GamePlayer> getGamePlayers() {
        return gamePlayers;
    }
}
