package com.hachi00008.constellationwars.player;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationManager;
import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import io.papermc.paper.event.entity.EntityLandEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;

import static com.hachi00008.constellationwars.item.ConstellationItem.skillItem;

public class PlayerListener implements Listener {
    private boolean foodConsume = false;

    private ConstellationManager getConstellationManager() {
        return ConstellationWars.get().getConstellationWarsManager().getConstellationManager();
    }

    @EventHandler
    public void onFoodItemConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Objects.requireNonNull(getConstellationManager().getConstellation(player)).setCooldown(10);
        Objects.requireNonNull(getConstellationManager().getConstellation(player)).startCooldown();
        foodConsume = true;
    }

    @EventHandler
    public void onSkillItemClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            if (event.getAction().isRightClick()) {
                Player player = event.getPlayer();
                if (!foodConsume) {
                        ItemStack clickItem = event.getItem();
                        if (clickItem == null) return;
                        if (clickItem.getItemMeta().getPersistentDataContainer().getOrDefault(skillItem, PersistentDataType.BOOLEAN, false)) {
                            Constellation constellation = getConstellationManager().getConstellation(player);
                            if (constellation == null) {
                                player.sendMessage(Component.text("能力(星座)が設定されていないため使用できません", NamedTextColor.RED));
                                return;
                            }

                            if (getConstellationManager().getConstellation(player).hasSkillCooldown()) {
                                int cooldownTick = getConstellationManager().getConstellation(player).getSkillCooldown();

                                player.sendMessage(Component.text("[ActiveSkill] クールダウン中... - ", NamedTextColor.RED).append(Component.text(cooldownTick, NamedTextColor.RED).decoration(TextDecoration.BOLD, true)).append(Component.text("Tick", NamedTextColor.RED)));
                                return;
                            }

                            getConstellationManager().useSkill(player);
                            player.sendMessage(Component.text("skillItem used [Active]"));
                        }

                        player.sendMessage(Component.text("Right Click!"));
                }
                foodConsume = false;
            }
        }
    }

    @EventHandler
    public void onSkillItemSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack swapMainHandItem = event.getMainHandItem();
        ItemStack swapOffHandItem = event.getOffHandItem();
        if (swapMainHandItem.getItemMeta().getPersistentDataContainer().getOrDefault(skillItem, PersistentDataType.BOOLEAN, false)) {
            event.setCancelled(true);

            Constellation constellation = getConstellationManager().getConstellation(player);
            if (constellation == null) {
                player.sendMessage(Component.text("能力(星座)が設定されていないため使用できません", NamedTextColor.RED));
                return;
            }

            getConstellationManager().useUlt(player);
            player.sendMessage(Component.text("skillItem used [Ultimate]"));

        } else {
            return;
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            if (getConstellationManager().getConstellation(player).getNoFallDamageState()) {
                getConstellationManager().getConstellation(player).resetNoFallDamage();
                event.setCancelled(true);
            }
        }
    }
}
