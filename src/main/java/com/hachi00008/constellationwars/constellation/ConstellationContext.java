package com.hachi00008.constellationwars.constellation;

import com.hachi00008.constellationwars.ConstellationWars;

public class ConstellationContext {
    private ConstellationWars constellationWars;

    public ConstellationContext(ConstellationWars constellationWars) {
        this.constellationWars = constellationWars;
    }

    public ConstellationWars constellationWars() {
        return constellationWars;
    }
}
