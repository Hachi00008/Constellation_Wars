package com.hachi00008.constellationwars.gameplayer;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationManager;
import com.hachi00008.constellationwars.player.PlayerData;
import io.papermc.paper.event.entity.EntityLandEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;

public class GamePlayerListener implements Listener {
    private GamePlayerManager gamePlayerManager;

    public GamePlayerListener(GamePlayerManager gamePlayerManager) {
        this.gamePlayerManager = gamePlayerManager;
    }

    private ConstellationManager getConstellationManager() {
        return ConstellationWars.get().getConstellationWarsManager().getConstellationManager();
    }

    private Constellation getConstellation(Player player) {
        return getConstellationManager().getConstellation(player);
    }

    private PlayerData getPlayerData() {
        return ConstellationWars.get().getPlayerData();
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            if (gamePlayerManager.getGamePlayer(player).isNoFallDamage()) {
                gamePlayerManager.getGamePlayer(player).setNoFallDamage(false);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onLand(EntityLandEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.getGameMode() != GameMode.CREATIVE) {
                if (gamePlayerManager.getGamePlayer(player).isNoFallDamage() && player.isGliding()) {
                    gamePlayerManager.getGamePlayer(player).setNoFallDamage(false);
                }
            } else {
                gamePlayerManager.getGamePlayer(player).setNoFallDamage(false);
            }
        }
    }

    @EventHandler
    public void onEntityAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            getPlayerData().addStarDust(player, 10);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getDamageSource().getDirectEntity() instanceof Player player) {
            getPlayerData().addStarDust(player, 30);
        }
    }
}
