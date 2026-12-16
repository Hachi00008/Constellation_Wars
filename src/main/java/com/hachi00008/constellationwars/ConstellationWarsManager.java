package com.hachi00008.constellationwars;

import com.hachi00008.constellationwars.constellation.ConstellationManager;

public class ConstellationWarsManager {
    private final ConstellationManager constellationManager;

    public ConstellationWarsManager(
            ConstellationManager constellationManager
    ) {
        this.constellationManager = constellationManager;
    }

    public ConstellationManager getConstellationManager() {
        return constellationManager;
    }
}
