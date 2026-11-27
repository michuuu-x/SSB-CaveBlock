package pl.dcplugins.caveblock.listener;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import pl.dcplugins.caveblock.config.CaveSettings;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.config.WorldSettings;
import pl.dcplugins.caveblock.message.MessagesService;

/**
 * Nie pozwala wyjść ponad sklepienie jaskini (gdy roof-y jest niżej niż limit świata).
 */
public final class RoofListener implements Listener {

    public static final String BYPASS_PERMISSION = "ssb-caveblock.roof.bypass";

    private final SuperiorSkyblock plugin;
    private final ConfigService config;
    private final MessagesService messages;

    public RoofListener(SuperiorSkyblock plugin, ConfigService config, MessagesService messages) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        int roofY = protectedRoofY(player, event.getBlock().getWorld());
        if (event.getBlock().getY() >= roofY) {
            event.setCancelled(true);
            messages.send(player, "roof-build-denied", MessagesService.placeholder("roof", roofY));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        PlayerTeleportEvent.TeleportCause cause = event.getCause();
        if (cause != PlayerTeleportEvent.TeleportCause.ENDER_PEARL
                && cause != PlayerTeleportEvent.TeleportCause.CONSUMABLE_EFFECT) {
            return;
        }

        Location target = event.getTo();
        int roofY = protectedRoofY(event.getPlayer(), target.getWorld());
        if (target.getY() >= roofY) {
            event.setCancelled(true);
            messages.send(event.getPlayer(), "roof-teleport-denied", MessagesService.placeholder("roof", roofY));
        }
    }

    /**
     * @return poziom sklepienia albo {@link Integer#MAX_VALUE}, gdy ochrona nie dotyczy gracza/świata
     */
    private int protectedRoofY(Player player, World world) {
        CaveSettings settings = config.settings();
        if (!settings.roofProtection() || world == null || player.hasPermission(BYPASS_PERMISSION)
                || !plugin.getGrid().isIslandsWorld(world)) {
            return Integer.MAX_VALUE;
        }
        WorldSettings worldSettings = settings.world(world.getEnvironment());
        return worldSettings != null ? worldSettings.roofY(world.getMaxHeight()) : Integer.MAX_VALUE;
    }
}
