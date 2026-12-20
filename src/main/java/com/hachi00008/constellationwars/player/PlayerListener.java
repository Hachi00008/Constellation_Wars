package com.hachi00008.constellationwars.player;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationManager;
import io.papermc.paper.event.entity.EntityLandEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import static com.hachi00008.constellationwars.item.ConstellationItem.skillItem;

public class PlayerListener implements Listener {
    private boolean foodConsume = false;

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
    public void onFoodItemConsume(PlayerItemConsumeEvent event) {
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
                                player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 2.0f);
                                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 0.5f);
                                return;
                            }

                            if (getConstellation(player).hasSkillCooldown()) {
                                int cooldownTick = getConstellation(player).getSkillCooldown();

                                player.sendMessage(Component.text("[ActiveSkill] クールダウン中... - ", NamedTextColor.RED).append(Component.text(cooldownTick, NamedTextColor.RED).decoration(TextDecoration.BOLD, true)).append(Component.text("Tick", NamedTextColor.RED)));
                                player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 2.0f);
                                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 0.5f);
                                return;
                            }

                            if (getConstellation(player).getActiveSkillCost() > getPlayerData().getCurrentStarDust(player)) {
                                player.sendMessage(Component.text("リソースが溜まっていないため使用できません", NamedTextColor.RED)
                                                .append(Component.text(" - ", NamedTextColor.WHITE))
                                                .append(Component.text("必要リソース", NamedTextColor.GRAY))
                                                .append(Component.text("：", NamedTextColor.WHITE))
                                                .append(Component.text(getConstellation(player).getActiveSkillCost(), NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)));
                                player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 2.0f);
                                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 0.5f);
                                return;
                            }

                            getConstellationManager().useSkill(player);
                            getPlayerData().removeStarDust(player, getConstellation(player).getActiveSkillCost());
                        }
                }
                foodConsume = false;
            }
        }
    }

    @EventHandler
    public void onSkillItemSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack swapInMainHandItem = event.getMainHandItem();
        ItemStack swapInOffHandItem = event.getOffHandItem();

        if (swapInOffHandItem.getItemMeta() != null && swapInOffHandItem.getItemMeta().getPersistentDataContainer().getOrDefault(skillItem, PersistentDataType.BOOLEAN, false)) return;

        if (swapInMainHandItem.getItemMeta().getPersistentDataContainer().getOrDefault(skillItem, PersistentDataType.BOOLEAN, false)) {
            event.setCancelled(true);

            Constellation constellation = getConstellationManager().getConstellation(player);
            if (constellation == null) {
                player.sendMessage(Component.text("能力(星座)が設定されていないため使用できません", NamedTextColor.RED));
                player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 2.0f);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 0.5f);
                return;
            }

            if (getConstellation(player).getUltimateSkillCost() > getPlayerData().getCurrentStarDust(player)) {
                player.sendMessage(Component.text("リソースが溜まっていないため使用できません", NamedTextColor.RED)
                        .append(Component.text(" - ", NamedTextColor.WHITE))
                        .append(Component.text("必要リソース", NamedTextColor.GRAY))
                        .append(Component.text("：", NamedTextColor.WHITE))
                        .append(Component.text(getConstellation(player).getUltimateSkillCost(), NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)));

                player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 2.0f);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 0.5f);
                return;
            }

            getConstellationManager().useUlt(player);
            getPlayerData().removeStarDust(player, getConstellation(player).getUltimateSkillCost());
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (getConstellation(player) == null) return;

            getConstellation(player).onDamage(event, player);
        }
    }

    @EventHandler
    public void onLand(EntityLandEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (getConstellation(player) == null) return;

            getConstellation(player).onLand(event, player);
        }
    }
}
