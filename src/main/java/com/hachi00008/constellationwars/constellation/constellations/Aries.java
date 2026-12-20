package com.hachi00008.constellationwars.constellation.constellations;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationContext;
import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import com.hachi00008.constellationwars.gameplayer.GamePlayer;
import com.hachi00008.constellationwars.gameplayer.GamePlayerManager;
import com.hachi00008.constellationwars.item.ConstellationItem;
import com.hachi00008.constellationwars.player.PlayerData;
import io.papermc.paper.event.entity.EntityLandEvent;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.hachi00008.constellationwars.item.ConstellationItem.flyingItem;

public class Aries extends Constellation {
    private boolean isFlying = false;
    private boolean isUltimateUsing = false;

    private final List<Location> hitPlayerLocations = new ArrayList<>();
    private int ultimateUsingTick;
    private final double ultimateRadius = 5.0;
    private final int ultimateParticleCount = 100;
    private final int escapeCircleTick = 30;

    public Aries(ConstellationContext context) {
        super(context, 300, 1000);
    }

    private GamePlayerManager getGamePlayerManager() {
        return ConstellationWars.get().getConstellationWarsManager().getGamePlayerManager();
    }

    private GamePlayer getGamePlayer(Player player) {
        return getGamePlayerManager().getGamePlayer(player);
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
        isFlying = false;
    }

    @Override
    protected void onReset() {
        Player player = getPlayer();
        if (player != null) {
            Objects.requireNonNull(player.getAttribute(Attribute.ARMOR)).setBaseValue(0);
            isFlying = false;
        }
    }

    @Override
    public void onActiveSkillUse() {
        Player player = getPlayer();
        if (player == null) return;

        setCooldown(600);
        startCooldown();

        getGamePlayer(player).setNoFallDamage(true);

        flying(player);
    }

    @Override
    public void onUltimateSkillUse() {
        Player player = getPlayer();
        if (player == null) return;

        ultimateSkill(player);
    }

    @Override
    protected void onTick() {
        Player player = getPlayer();
        if (player == null) return;

        World world = player.getWorld();

        if (isFlying) {
            world.spawnParticle(Particle.FIREWORK, player.getLocation(), 5, 0.1, 0.3, 0.1, 0.3);
        }

        if (isUltimateUsing) {
            if (ultimateUsingTick >= escapeCircleTick) {
                for (Location hitLocation : hitPlayerLocations) {
                    addDamageAndGlowing(hitLocation, ultimateRadius);
                    spawnCircleParticles(world, hitLocation, ultimateRadius, ultimateParticleCount, 50, Particle.FIREWORK);

                    world.playSound(hitLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
                }

                isUltimateUsing = false;
                hitPlayerLocations.clear();
            }

            for (Location hitPlayerLocation : hitPlayerLocations) {
                spawnCircleParticles(world, hitPlayerLocation, ultimateRadius, ultimateParticleCount, 0, Particle.WHITE_SMOKE);

                double progress = (double) ultimateUsingTick / escapeCircleTick;
                double currentRadius = ultimateRadius * progress;

                spawnCircleParticles(world, hitPlayerLocation, currentRadius, ultimateParticleCount, 0, Particle.ELECTRIC_SPARK);
            }

            ultimateUsingTick++;
        }
    }

    @Override
    public void onDamage(EntityDamageEvent event, Player player) {
        if (isFlying) {
            resetFlying(player);
        }

        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            getPlayerData().addStarDust(player, 10);
        }
    }

    @Override
    public void onLand(EntityLandEvent event, Player player) {
        if (isFlying) {
            resetFlying(player);
        }
    }

    private void flying(Player player) {
        if (player == null) return;
        World world = player.getWorld();
        Location location = player.getLocation();

        player.setVelocity(new Vector(0.0, 3.0, 0.0));

        PotionEffect glowing = new PotionEffect(PotionEffectType.GLOWING, PotionEffect.INFINITE_DURATION, 0).withIcon(false).withAmbient(false).withParticles(false);
        player.addPotionEffect(glowing);
        world.playSound(location, Sound.ENTITY_ALLAY_HURT, 1.0f, 2.0f);
        world.playSound(location, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 1.5f);
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 2.0f);
        world.playSound(location, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 25.0f, 1.0f);

        isFlying = true;

        if (player.getEquipment().getChestplate().isEmpty()) {
            player.getEquipment().setChestplate(ConstellationItem.FLYING_ITEM);
        } else {
            ItemStack chestItem = player.getEquipment().getChestplate();
            if (chestItem.getType() == Material.ELYTRA) return;

            ItemMeta meta = chestItem.getItemMeta();
            if (meta == null) return;

            meta.setGlider(true);
            meta.setUnbreakable(true);

            chestItem.setItemMeta(meta);
        }
    }

    private void resetFlying(Player player) {
        if (player.hasPotionEffect(PotionEffectType.GLOWING)) {
            player.removePotionEffect(PotionEffectType.GLOWING);
        }
        if (getGamePlayer(player).isNoFallDamage()) {
            ItemStack chestItem = player.getEquipment().getChestplate();
            isFlying = false;

            if ((chestItem.getType() == Material.ELYTRA && !chestItem.getItemMeta().getPersistentDataContainer().getOrDefault(flyingItem, PersistentDataType.BOOLEAN, false)) || chestItem.getItemMeta() == null) return;

            if (chestItem.getItemMeta().getPersistentDataContainer().getOrDefault(flyingItem, PersistentDataType.BOOLEAN, false)) {
                player.getEquipment().setChestplate(ItemStack.empty());
                return;
            }

            ItemMeta meta = chestItem.getItemMeta();

            meta.setGlider(false);
            meta.setUnbreakable(false);

            chestItem.setItemMeta(meta);
        }
    }

    private void ultimateSkill(Player player) {
        World world = player.getWorld();
        Location playerLocation = player.getLocation();

        for (Player hitPlayer : Bukkit.getOnlinePlayers()) {
            if (hitPlayer.getUniqueId().equals(playerUUID)) continue;

            Location hitPlayerLocation = hitPlayer.getLocation();
            hitPlayerLocations.add(hitPlayerLocation.clone());

            world.spawnParticle(Particle.FIREWORK, hitPlayerLocation, 100, 0, 25, 0, 0);
            hitPlayer.playSound(hitPlayerLocation, Sound.BLOCK_AMETHYST_BLOCK_BREAK, 0.5f, 1.5f);
            hitPlayer.playSound(hitPlayerLocation, Sound.BLOCK_AMETHYST_BLOCK_PLACE, 0.5f, 1.0f);
            hitPlayer.playSound(hitPlayerLocation, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.0f);

            hitPlayer.playSound(playerLocation, Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.0f);
        }

        player.playSound(playerLocation, Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.0f);
        player.playSound(playerLocation, Sound.BLOCK_END_PORTAL_SPAWN, 0.3f, 1.5f);
        world.spawnParticle(Particle.TRIAL_SPAWNER_DETECTION_OMINOUS, playerLocation, 30, 0.5, 1.0, 0.5, 0);

        ultimateUsingTick = 0;
        isUltimateUsing = true;
    }

    private void spawnCircleParticles(World world, Location location, double radius, int particleCount, double offsetY, Particle particle) {
        for (int i = 0; i < particleCount; i++) {
            double angle = 2 * Math.PI * i / particleCount;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            Location loc = location.clone().add(x, 0.2, z);
            world.spawnParticle(particle, loc, 1, 0, offsetY, 0, 0);
        }
    }

    private void addDamageAndGlowing(Location location, double radius) {
        PotionEffect glowing = new PotionEffect(PotionEffectType.GLOWING, 600, 0).withAmbient(false);

        for (Player hitPlayer : location.getNearbyPlayers(radius)) {
            hitPlayer.damage(3);
            hitPlayer.addPotionEffect(glowing);
            hitPlayer.playSound(hitPlayer.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 0.5f, 0.5f);
        }
    }
}
