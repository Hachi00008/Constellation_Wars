package com.hachi00008.constellationwars.constellation;

import io.papermc.paper.event.entity.EntityLandEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import static com.hachi00008.constellationwars.item.ConstellationItem.SKILL_ITEM;

import java.util.UUID;

public abstract class Constellation {
    protected UUID playerUUID;
    protected final ConstellationContext context;
    protected final int activeSkillCost;
    protected final int ultimateSkillCost;
    private boolean cooldownMessageFlag = false;

    public Constellation(ConstellationContext context, int activeSkillCost, int ultimateSkillCost) {
        this.context = context;
        this.activeSkillCost = activeSkillCost;
        this.ultimateSkillCost = ultimateSkillCost;
    }

    @NotNull
    public abstract ConstellationTypes getType();

    @Nullable
    public Player getPlayer() {
        return Bukkit.getPlayer(playerUUID);
    }

    public final void init(Player player) {
        this.playerUUID = player.getUniqueId();
        onInit(player);
    }

    protected void onInit(Player player) {}

    public final void reset() {
        onReset();
        Player player = getPlayer();
        if (player != null) {
            setCooldown(0);
        }
    }

    protected void onReset() {}

    public final void tick() {
        onTick();
        Player player = getPlayer();
        if (cooldownMessageFlag && player != null) {
            if (!hasSkillCooldown()) {
                Location location = player.getLocation();

                cooldownMessageFlag = false;
                player.sendMessage(Component.text("- スキル使用可能 -", NamedTextColor.AQUA));
                player.playSound(location, Sound.ITEM_CROSSBOW_LOADING_END, 1.0f, 1.0f);
                player.playSound(location, Sound.BLOCK_PISTON_CONTRACT, 1.0f, 2.0f);
                player.playSound(location, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.5f);
            }
        }
    }

    protected void onTick() {}

    public boolean hasSkillCooldown() {
        Player player = getPlayer();
        if (player == null) return false;
        return player.hasCooldown(SKILL_ITEM);
    }

    public int getSkillCooldown() {
        Player player = getPlayer();
        if (player == null) return 0;
        return player.getCooldown(SKILL_ITEM);
    }

    public void setCooldown(int tick) {
        Player player = getPlayer();
        if (player == null) return;
        player.setCooldown(SKILL_ITEM, tick);
    }

    public void startCooldown() {
        cooldownMessageFlag = true;
    }

    public int getActiveSkillCost() {
        return activeSkillCost;
    }

    public int getUltimateSkillCost() {
        return ultimateSkillCost;
    }

    // イベントトリガー

    public void onActiveSkillUse() {}

    public void onUltimateSkillUse() {}

    public void onLand(EntityLandEvent event, Player player) {}

    public void onDamage(EntityDamageEvent event, Player player) {}
}