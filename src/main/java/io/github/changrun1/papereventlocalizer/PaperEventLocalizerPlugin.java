package io.github.changrun1.papereventlocalizer;

import net.essentialsx.api.v2.services.discord.DiscordService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class PaperEventLocalizerPlugin extends JavaPlugin {
    private volatile TranslationCatalog catalog;
    private volatile String loadError;
    private DiscordEventListener listener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        RegisteredServiceProvider<DiscordService> provider = Bukkit.getServicesManager().getRegistration(DiscordService.class);
        if (provider == null) {
            getLogger().severe("EssentialsX Discord service is unavailable; disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        DiscordService discord = provider.getProvider();
        register(discord, DiscordEventListener.DEATH);
        register(discord, DiscordEventListener.ADVANCEMENT);
        register(discord, DiscordEventListener.KICK);
        listener = new DiscordEventListener(discord, new ComponentTranslator(), () -> catalog, this::getConfig);
        Bukkit.getPluginManager().registerEvents(listener, this);
        loadTranslations();
    }

    private void register(DiscordService discord, net.essentialsx.api.v2.services.discord.MessageType type) {
        if (!discord.isRegistered(type.getKey())) {
            discord.registerMessageType(this, type);
        }
    }

    private void loadTranslations() {
        catalog = null;
        loadError = null;
        String locale = getConfig().getString("locale", "zh_tw").toLowerCase();
        int timeoutSeconds = Math.max(3, getConfig().getInt("download-timeout-seconds", 15));
        Path cache = getDataFolder().toPath().resolve("cache");
        MojangTranslationDownloader downloader = new MojangTranslationDownloader(Duration.ofSeconds(timeoutSeconds));
        CompletableFuture.supplyAsync(() -> {
            try {
                return downloader.load(Bukkit.getMinecraftVersion(), locale, cache);
            } catch (Exception exception) {
                throw new RuntimeException(exception);
            }
        }).whenComplete((loaded, throwable) -> Bukkit.getScheduler().runTask(this, () -> {
            if (throwable != null) {
                loadError = throwable.getCause() == null ? throwable.getMessage() : throwable.getCause().getMessage();
                getLogger().severe("Unable to load translations: " + loadError);
                return;
            }
            catalog = loaded;
            getLogger().info("Loaded " + loaded.size() + " translations for " + loaded.locale() + ".");
        }));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            sender.sendMessage(catalog == null
                    ? "PaperEventLocalizer: 尚未就緒" + (loadError == null ? "（下載中）" : "（" + loadError + "）")
                    : "PaperEventLocalizer: " + catalog.locale() + "，共 " + catalog.size() + " 筆翻譯");
            return true;
        }
        if ("reload".equalsIgnoreCase(args[0])) {
            reloadConfig();
            loadTranslations();
            sender.sendMessage("PaperEventLocalizer: 已重新載入設定，正在載入語系。");
            return true;
        }
        if ("test".equalsIgnoreCase(args[0])) {
            if (catalog == null) {
                sender.sendMessage("PaperEventLocalizer: 語系尚未就緒。");
                return true;
            }
            listener.send(DiscordEventListener.DEATH, "messages.death", Map.of("deathmessage", "[測試] Steve 被殭屍殺死了"));
            listener.send(DiscordEventListener.ADVANCEMENT, "messages.advancement", Map.of("displayname", "[測試] Steve", "advancement", "石器時代"));
            listener.send(DiscordEventListener.KICK, "messages.kick", Map.of("displayname", "[測試] Steve", "reason", "連線逾時"));
            sender.sendMessage("PaperEventLocalizer: 已送出三則 Discord 測試通知。");
            return true;
        }
        return false;
    }
}
