package com.hachi00008.constellationwars;

import com.hachi00008.constellationwars.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;

public class EventListener implements Listener {
    private PlayerData playerData;

    public EventListener(PlayerData playerData) {
        this.playerData = playerData;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.HAND) {
            Player player = event.getPlayer();

            if (event.getAction().isRightClick()) {

            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        playerData.maxStarDust.putIfAbsent(player.getUniqueId(), 1000);
        playerData.currentStarDust.putIfAbsent(player.getUniqueId(), 0);
    }

    @EventHandler
    public void onEntityAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            // player.sendMessage("attack");
            playerData.addStarDust(player, 10);
            // player.sendMessage("progress: " + playerData.getStarDustProgress(player));
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getDamageSource().getDirectEntity() instanceof Player player) {
            playerData.addStarDust(player, 30);
        }
    }
}
