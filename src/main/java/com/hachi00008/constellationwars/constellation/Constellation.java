package com.hachi00008.constellationwars.constellation;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import static com.hachi00008.constellationwars.item.ConstellationItem.SKILL_ITEM;

import java.util.UUID;

public abstract class Constellation {
    protected UUID playerUUID;
    protected final ConstellationContext context;
    private boolean cooldownMessageFlag = false;
    private boolean noFallDamage = false;

    public Constellation(ConstellationContext context) {
        this.context = context;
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
            if (hasSkillCooldown()) {

            } else {
                cooldownMessageFlag = false;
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

    public boolean getNoFallDamageState() {
        return noFallDamage;
    }

    public void setNoFallDamage() {
        noFallDamage = true;
    }

    public void resetNoFallDamage() {
        noFallDamage = false;
    }


    // * 能力の発動トリガー

    public void onActiveSkillUse() {}

    public void onUltimateSkillUse() {}
}