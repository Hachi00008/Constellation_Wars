package com.hachi00008.constellationwars;

import com.hachi00008.constellationwars.constellation.ConstellationManager;
import com.hachi00008.constellationwars.gameplayer.GamePlayerManager;

public class ConstellationWarsManager {
    private final ConstellationManager constellationManager;
    private final GamePlayerManager gamePlayerManager;

    public ConstellationWarsManager(
            ConstellationManager constellationManager,
            GamePlayerManager gamePlayerManager
    ) {
        this.constellationManager = constellationManager;
        this.gamePlayerManager = gamePlayerManager;
    }

    public ConstellationManager getConstellationManager() {
        return constellationManager;
    }

    public GamePlayerManager getGamePlayerManager() {
        return gamePlayerManager;
    }
}
