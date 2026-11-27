package pl.dcplugins.caveblock.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import pl.dcplugins.caveblock.config.ConfigService;
import pl.dcplugins.caveblock.hook.PlaceholderApiHook;

import java.time.Duration;
import java.util.List;

/**
 * Wysyła wiadomości z messages.yml kanałami: message, message-list, actionbar, title, subtitle.
 */
public final class MessagesService {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final String PREFIX_KEY = "prefix";
    private static final String TIME_SEPARATOR = ";";
    private static final long MILLIS_PER_SECOND = 1000L;

    private final ConfigService config;
    private final PlaceholderApiHook placeholderApi;

    public MessagesService(ConfigService config, PlaceholderApiHook placeholderApi) {
        this.config = config;
        this.placeholderApi = placeholderApi;
    }

    public static TagResolver placeholder(String key, Object value) {
        return Placeholder.unparsed(key, String.valueOf(value));
    }

    public void send(Player player, String path, TagResolver... placeholders) {
        ConfigurationSection section = config.messages().getConfigurationSection(path);
        if (section == null) {
            return;
        }

        String prefix = config.messages().getString(PREFIX_KEY, "");
        TagResolver resolver = TagResolver.resolver(
                TagResolver.resolver(placeholders),
                Placeholder.parsed(PREFIX_KEY, prefix));

        String message = section.getString("message");
        if (isSet(message)) {
            player.sendMessage(parse(player, prefix + message, resolver));
        }

        List<String> lines = section.getStringList("message-list");
        for (String line : lines) {
            player.sendMessage(parse(player, line, resolver));
        }

        String actionBar = section.getString("actionbar");
        if (isSet(actionBar)) {
            player.sendActionBar(parse(player, actionBar, resolver));
        }

        sendTitle(player, section, resolver);
    }

    private void sendTitle(Player player, ConfigurationSection section, TagResolver resolver) {
        String title = section.getString("title");
        String subtitle = section.getString("subtitle");
        if (!isSet(title) && !isSet(subtitle)) {
            return;
        }

        String timing = isSet(title) ? section.getString("time-title") : section.getString("time-subtitle");
        player.showTitle(Title.title(
                isSet(title) ? parse(player, title, resolver) : Component.empty(),
                isSet(subtitle) ? parse(player, subtitle, resolver) : Component.empty(),
                parseTimes(timing)));
    }

    private Component parse(Player player, String text, TagResolver resolver) {
        return MINI_MESSAGE.deserialize(placeholderApi.apply(player, text), resolver);
    }

    /**
     * "wejście;trwanie;wyjście" w sekundach, np. "0.5;2;0.5". Błędny format = domyślne czasy.
     */
    private static Title.Times parseTimes(String timing) {
        if (!isSet(timing)) {
            return Title.DEFAULT_TIMES;
        }
        String[] parts = timing.split(TIME_SEPARATOR);
        if (parts.length != 3) {
            return Title.DEFAULT_TIMES;
        }
        try {
            return Title.Times.times(seconds(parts[0]), seconds(parts[1]), seconds(parts[2]));
        } catch (NumberFormatException exception) {
            return Title.DEFAULT_TIMES;
        }
    }

    private static Duration seconds(String value) {
        return Duration.ofMillis(Math.round(Double.parseDouble(value.trim()) * MILLIS_PER_SECOND));
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
