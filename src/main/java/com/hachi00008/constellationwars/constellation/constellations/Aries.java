package com.hachi00008.constellationwars.constellation.constellations;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationContext;
import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import com.hachi00008.constellationwars.player.PlayerData;
import net.kyori.adventure.text.Component;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class Aries extends Constellation {
    public Aries(ConstellationContext context) {
        super(context);
    }

    private PlayerData getPlayerData() {
        return ConstellationWars.get().getPlayerData();
    }

    @Override
    public @NotNull ConstellationTypes getType() {
        return ConstellationTypes.ARIES;
    }

    @Override
    protected void onInit(Player player) {
        Objects.requireNonNull(player.getAttribute(Attribute.ARMOR)).setBaseValue(2);
    }

    @Override
    protected void onReset() {
        Player player = getPlayer();
        if (player != null) {
            Objects.requireNonNull(player.getAttribute(Attribute.ARMOR)).setBaseValue(0);
        }
    }

    @Override
    public void onActiveSkillUse() {
        Player player = getPlayer();
        if (player == null) return;

        getPlayerData().removeStarDust(player, 100);
        setCooldown(600);
        startCooldown();

        setNoFallDamage();

        flying(player);
    }

    private void flying(Player player) {
        player.setVelocity(new Vector(0.0, 3.0, 0.0));

        if (player.getEquipment().getChestplate().isEmpty()) {
            player.sendMessage(Component.text("haven't chestplate"));
        } else {
            player.sendMessage(Component.text("have chestplate"));
        }
    }
}
