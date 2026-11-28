package pl.dcplugins.caveblock.listener;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.world.Dimension;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import pl.dcplugins.caveblock.config.CaveSettings;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.config.WorldSettings;
import pl.dcplugins.caveblock.message.MessagesService;
import pl.dcplugins.caveblock.util.PlayerSpace;

/**
 * Ratunek przed teleportem na sklepienie jaskini.
 * <p>
 * Gdy dom wyspy przestaje być bezpieczny (np. zasypany), SSB2 teleportuje gracza na najwyższy blok
 * w kolumnie - w świecie z litej skały to bedrockowe sklepienie. Listener przekierowuje taki teleport
 * do domu wyspy i drąży w nim miejsce na gracza.
 */
public final class TeleportRescueListener implements Listener {

    private final SuperiorSkyblock plugin;
    private final ConfigService config;
    private final MessagesService messages;

    public TeleportRescueListener(SuperiorSkyblock plugin, ConfigService config, MessagesService messages) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        CaveSettings settings = config.settings();
        Location target = event.getTo();
        World world = target.getWorld();
        if (!settings.teleportRescue() || world == null || !plugin.getGrid().isIslandsWorld(world)) {
            return;
        }

        WorldSettings worldSettings = settings.world(world.getEnvironment());
        if (worldSettings == null || target.getBlockY() < worldSettings.roofY(world.getMaxHeight())) {
            return;
        }

        Island island = plugin.getGrid().getIslandAt(target);
        Dimension dimension = plugin.getGrid().getIslandsWorldDimension(world);
        Location home = island == null || dimension == null ? null : island.getIslandHome(dimension);
        if (home == null || home.getWorld() == null || !home.getWorld().equals(world)
                || home.getBlockY() >= worldSettings.roofY(world.getMaxHeight())) {
            return;
        }

        PlayerSpace.clear(home, worldSettings.mainBlock());
        event.setTo(home);
        messages.send(event.getPlayer(), "teleport-rescued");
    }
}
