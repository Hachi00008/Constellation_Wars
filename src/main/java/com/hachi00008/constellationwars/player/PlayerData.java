package com.hachi00008.constellationwars.player;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerData {
    public final Map<UUID, Integer> currentStarDust = new HashMap<>();
    public final Map<UUID, Integer> maxStarDust = new HashMap<>();

    public int getCurrentStarDust(Player player) {
        return currentStarDust.computeIfAbsent(
            player.getUniqueId(),
            _ -> 0
        );
    }

    public int getMaxStarDust(Player player) {
        return maxStarDust.computeIfAbsent(
            player.getUniqueId(),
            _ -> 1000
        );
    }

    public float getStarDustProgress(Player player) {
        int current = getCurrentStarDust(player);
        int max = getMaxStarDust(player);

        float progress = (float) current / max;

        return Math.min(progress, 1.0f);
    }

    public void addStarDust(Player player, int value) {
        // player.sendMessage("v: " + Math.min(getCurrentStarDust(player) + value, getMaxStarDust(player)));
        // player.sendMessage("Player UUID : " + player.getUniqueId());
        currentStarDust.put(player.getUniqueId(), Math.min(getCurrentStarDust(player) + value, getMaxStarDust(player)));
    }

    public void removeStarDust(Player player, int value) {
        currentStarDust.put(player.getUniqueId(), Math.max(getCurrentStarDust(player) - value, 0));
    }
}
