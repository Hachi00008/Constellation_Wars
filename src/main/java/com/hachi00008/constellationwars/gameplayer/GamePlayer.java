package com.hachi00008.constellationwars.gameplayer;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class GamePlayer {
    private final ConstellationWars constellationWars;
    private final UUID playerUUID;
    private boolean isNoFallDamage;

    public GamePlayer(ConstellationWars constellationWars, Player player) {
        this.constellationWars = constellationWars;
        this.playerUUID = player.getUniqueId();
    }

    @Nullable
    public Constellation getConstellation() {
        return constellationWars.getConstellationWarsManager().getConstellationManager().getConstellation(playerUUID);
    }

    @Nullable
    public Player getPlayer() {
        return Bukkit.getPlayer(playerUUID);
    }

    public boolean isNoFallDamage() {
        return isNoFallDamage;
    }

    public void setNoFallDamage(boolean isNoFallDamage) {
        this.isNoFallDamage = isNoFallDamage;
    }
}
