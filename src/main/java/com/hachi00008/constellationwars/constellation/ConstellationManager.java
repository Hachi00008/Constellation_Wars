package com.hachi00008.constellationwars.constellation;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class ConstellationManager {
    private final Map<UUID, Constellation> constellations = new HashMap<>();
    private final ConstellationContext context;
    private final BukkitTask updateTask;

    public ConstellationManager(ConstellationContext context) {
        this.context = context;
        updateTask = new BukkitRunnable() {
            @Override
            public void run() {
                update();
            }
        }.runTaskTimer(context.constellationWars(), 0L, 1L);
    }

    @Nullable
    public Constellation getConstellation(Player player) {
        return constellations.get(player.getUniqueId());
    }

    @Nullable
    public Constellation getConstellation(UUID playerUUID) {
        return constellations.get(playerUUID);
    }

    public Set<UUID> getKeySet() {
        return constellations.keySet();
    }

    public Collection<Constellation> getValues() {
        return constellations.values();
    }

    public void setConstellation(Player player, ConstellationTypes type) {
        Constellation old = constellations.remove(player.getUniqueId());
        if (old != null) old.reset();

        Constellation constellation = ConstellationRegistry.create(type, context);
        if (constellation == null) return;

        constellation.init(player);
        constellations.put(player.getUniqueId(), constellation);
    }

    public void resetConstellation(Player player) {
        Constellation constellation = constellations.remove(player.getUniqueId());
        if (constellation != null) constellation.reset();
    }

    public void allResetConstellations() {
        for (Constellation constellation : constellations.values()) {
            constellation.reset();
        }
    }

    public Constellation createConstellation(ConstellationTypes type) {
        return ConstellationRegistry.create(type, context);
    }

    private void update() {
        for (Constellation constellation : new HashSet<>(constellations.values())) {
            constellation.tick();
        }
    }

    public void useSkill(Player player) {
        Constellation constellation = getConstellation(player);
        Objects.requireNonNull(constellation).onActiveSkillUse();
    }

    public void useUlt(Player player) {
        Constellation constellation = getConstellation(player);
        Objects.requireNonNull(constellation).onUltimateSkillUse();
    }
}
