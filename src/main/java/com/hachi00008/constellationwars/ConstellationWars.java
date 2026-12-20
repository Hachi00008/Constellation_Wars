package com.hachi00008.constellationwars;

import com.hachi00008.constellationwars.command.StarDustCommand;
import com.hachi00008.constellationwars.constellation.ConstellationContext;
import com.hachi00008.constellationwars.constellation.ConstellationManager;
import com.hachi00008.constellationwars.constellation.ConstellationRegistry;
import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import com.hachi00008.constellationwars.constellation.constellations.Aries;
import com.hachi00008.constellationwars.gameplayer.GamePlayerListener;
import com.hachi00008.constellationwars.gameplayer.GamePlayerManager;
import com.hachi00008.constellationwars.player.PlayerData;
import com.hachi00008.constellationwars.player.PlayerListener;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class ConstellationWars extends JavaPlugin {
    private static ConstellationWars instance;
    private PlayerData playerData;
    ConstellationWarsManager constellationWarsManagers;

    @Override
    public void onEnable() {
        instance = this;

        // Managers
        constellationWarsManagers = createManagers();

        // 星座(能力)の登録
        registerConstellations();

        playerData = new PlayerData();

        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new GamePlayerListener(getConstellationWarsManager().getGamePlayerManager()), this);

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(new StarDustCommand().buildCommand(playerData));
        });

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.sendActionBar(Component.text(playerData.getCurrentStarDust(player), NamedTextColor.AQUA).decoration(TextDecoration.BOLD, true).append(Component.text("/" + playerData.getMaxStarDust(player), NamedTextColor.WHITE)));
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    @Override
    public void onDisable() {
        constellationWarsManagers.getConstellationManager().allResetConstellations();
    }

    public static ConstellationWars get() {
        return instance;
    }

    private ConstellationWarsManager createManagers() {
        ConstellationContext constellationContext = new ConstellationContext(this);

        return new ConstellationWarsManager(
                new ConstellationManager(constellationContext),
                new GamePlayerManager(this)
        );
    }

    private void registerConstellations() {
        ConstellationRegistry.register(ConstellationTypes.ARIES, Aries::new);
    }

    public ConstellationWarsManager getConstellationWarsManager() {
        return constellationWarsManagers;
    }

    public PlayerData getPlayerData() {
        return playerData;
    }
}
