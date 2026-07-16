package io.github.changrun1.papereventlocalizer;

import net.essentialsx.api.v2.services.discord.DiscordService;
import net.essentialsx.api.v2.services.discord.MessageType;
import net.kyori.adventure.text.Component;
import io.papermc.paper.advancement.AdvancementDisplay;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerKickEvent;

import java.util.Map;
import java.util.function.Supplier;

final class DiscordEventListener implements Listener {
    static final MessageType DEATH = new MessageType("localized-death");
    static final MessageType ADVANCEMENT = new MessageType("localized-advancement");
    static final MessageType KICK = new MessageType("localized-kick");

    private final DiscordService discord;
    private final ComponentTranslator translator;
    private final Supplier<TranslationCatalog> catalogSupplier;
    private final Supplier<FileConfiguration> configSupplier;

    DiscordEventListener(DiscordService discord, ComponentTranslator translator,
                         Supplier<TranslationCatalog> catalogSupplier,
                         Supplier<FileConfiguration> configSupplier) {
        this.discord = discord;
        this.translator = translator;
        this.catalogSupplier = catalogSupplier;
        this.configSupplier = configSupplier;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Component death = event.deathMessage();
        if (death == null || catalogSupplier.get() == null) {
            return;
        }
        send(DEATH, "messages.death", Map.of("deathmessage", translator.render(death, catalogSupplier.get())));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        AdvancementDisplay display = event.getAdvancement().getDisplay();
        if (display == null || !display.doesAnnounceToChat() || catalogSupplier.get() == null) {
            return;
        }
        String path = event.getAdvancement().getKey().getKey().replace('/', '.');
        String key = "advancements." + path + ".title";
        String title = catalogSupplier.get().find(key)
                .orElseGet(() -> translator.render(display.title(), catalogSupplier.get()));
        send(ADVANCEMENT, "messages.advancement", Map.of(
                "displayname", event.getPlayer().getName(),
                "advancement", title));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        TranslationCatalog catalog = catalogSupplier.get();
        if (catalog == null) {
            return;
        }
        String reason = translator.render(event.reason(), catalog);
        if (configSupplier.get().isConfigurationSection("kick-reason-aliases")) {
            Object alias = configSupplier.get().getConfigurationSection("kick-reason-aliases").getValues(false).get(reason);
            if (alias instanceof String translated) {
                reason = translated;
            }
        }
        send(KICK, "messages.kick", Map.of(
                "displayname", event.getPlayer().getName(),
                "reason", reason));
    }

    void send(MessageType type, String templatePath, Map<String, String> values) {
        String message = configSupplier.get().getString(templatePath, "");
        for (Map.Entry<String, String> entry : values.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        if (!message.isBlank()) {
            discord.sendMessage(type, message, false);
        }
    }
}
