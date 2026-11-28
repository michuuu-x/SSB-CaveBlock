package pl.dcplugins.caveblock.listener;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import pl.dcplugins.caveblock.ModuleInfo;
import pl.dcplugins.caveblock.config.CaveSettings;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.config.SuffocationRescueSettings;
import pl.dcplugins.caveblock.config.WorldSettings;
import pl.dcplugins.caveblock.message.MessagesService;
import pl.dcplugins.caveblock.util.PlayerSpace;

/**
 * Ratunek przed uduszeniem w skale. Działa dla członków i coop wyspy, na której stoi gracz:
 * <ul>
 *     <li>obrażenia od duszenia są anulowane, a wokół gracza wykopywane jest miejsce,</li>
 *     <li>po teleporcie do świata wysp moduł sprawdza, czy gracz nie stoi w bloku, i w razie potrzeby go uwalnia.</li>
 * </ul>
 */
public final class SuffocationRescueListener implements Listener {

    private final SuperiorSkyblock plugin;
    private final ConfigService config;
    private final MessagesService messages;

    public SuffocationRescueListener(SuperiorSkyblock plugin, ConfigService config, MessagesService messages) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSuffocate(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.SUFFOCATION || !(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!config.settings().suffocationRescue().enabled() || !canRescue(player, player.getLocation())) {
            return;
        }

        event.setCancelled(true);
        rescue(player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        SuffocationRescueSettings settings = config.settings().suffocationRescue();
        World world = event.getTo().getWorld();
        Plugin ssb = Bukkit.getPluginManager().getPlugin(ModuleInfo.SSB_PLUGIN_NAME);
        if (!settings.enabled() || ssb == null || world == null || !plugin.getGrid().isIslandsWorld(world)) {
            return;
        }

        Player player = event.getPlayer();
        player.getScheduler().runDelayed(ssb, task -> {
            if (PlayerSpace.isBlocked(player.getLocation()) && canRescue(player, player.getLocation())) {
                rescue(player);
            }
        }, null, settings.teleportCheckDelayTicks());
    }

    private void rescue(Player player) {
        Location location = player.getLocation();
        CaveSettings settings = config.settings();
        WorldSettings world = location.getWorld() == null ? null : settings.world(location.getWorld().getEnvironment());
        PlayerSpace.clear(location, world == null ? null : world.mainBlock());
        messages.send(player, "suffocation-rescued");
    }

    /**
     * Ratujemy tylko w świecie wysp i tylko członków lub coop wyspy, na której stoi gracz.
     */
    private boolean canRescue(Player player, Location location) {
        World world = location.getWorld();
        if (world == null || !plugin.getGrid().isIslandsWorld(world)) {
            return false;
        }
        Island island = plugin.getGrid().getIslandAt(location);
        if (island == null) {
            return false;
        }
        SuperiorPlayer superiorPlayer = plugin.getPlayers().getSuperiorPlayer(player);
        return island.isMember(superiorPlayer) || island.isCoop(superiorPlayer);
    }
}
