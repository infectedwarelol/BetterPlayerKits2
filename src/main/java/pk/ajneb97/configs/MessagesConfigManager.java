package pk.ajneb97.configs;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import pk.ajneb97.PlayerKits2;
import pk.ajneb97.configs.model.CommonConfig;
import pk.ajneb97.managers.MessagesManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MessagesConfigManager {

    private final PlayerKits2 plugin;
    private final CommonConfig configFile;
    private final Map<String, FileConfiguration> languages = new ConcurrentHashMap<>();

    public static final List<String> BUNDLED_LANGUAGES = List.of(
            "en", "es", "fr", "de", "pt_br", "it", "nl", "pl", "ru", "tr", "zh_cn", "ja", "ko");
    private static final String LANGUAGE_FOLDER = "lang";

    public MessagesConfigManager(PlayerKits2 plugin){
        this.plugin = plugin;
        this.configFile = new CommonConfig("messages.yml",plugin,null, false);
        this.configFile.registerConfig();
        checkUpdate();
    }

    public void configure(){
        FileConfiguration config = configFile.getConfig();

        MessagesManager msgManager = new MessagesManager();
        msgManager.setTimeSeconds(config.getString("seconds"));
        msgManager.setTimeMinutes(config.getString("minutes"));
        msgManager.setTimeHours(config.getString("hours"));
        msgManager.setTimeDays(config.getString("days"));
        msgManager.setPrefix(config.getString("prefix"));
        msgManager.setRequirementsMessageStatusSymbolTrue(config.getString("requirementsMessageStatusSymbolTrue"));
        msgManager.setRequirementsMessageStatusSymbolFalse(config.getString("requirementsMessageStatusSymbolFalse"));
        msgManager.setCooldownPlaceholderReady(config.getString("cooldownPlaceholderReady"));

        this.plugin.setMessagesManager(msgManager);
        loadLanguages();
    }

    private void loadLanguages(){
        File folder = new File(plugin.getDataFolder(), LANGUAGE_FOLDER);
        for(String code : BUNDLED_LANGUAGES){
            File file = new File(folder, code + ".yml");
            if(!file.exists()){
                plugin.saveResource(LANGUAGE_FOLDER + "/" + code + ".yml", false);
            }
        }
        languages.clear();
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if(files == null){
            return;
        }
        FileConfiguration fallback = configFile.getConfig();
        for(File file : files){
            YamlConfiguration language = new YamlConfiguration();
            try{
                language.load(file);
            }catch(IOException | InvalidConfigurationException error){
                plugin.getLogger().severe("Could not load language file "+file.getPath()+": "+error.getMessage());
                continue;
            }
            language.setDefaults(fallback);
            String code = file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT);
            languages.put(code, language);
        }
    }

    public FileConfiguration getConfig(CommandSender sender){
        if(!(sender instanceof Player player) || !plugin.getConfigsManager().getMainConfigManager().isPerPlayerLanguage()){
            return getDefaultLanguageConfig();
        }
        String locale = getLocale(player);
        if(locale == null || locale.isEmpty()){
            return getDefaultLanguageConfig();
        }
        String normalized = locale.toLowerCase(Locale.ROOT).replace('-', '_');
        FileConfiguration exact = languages.get(normalized);
        if(exact != null){
            return exact;
        }
        int separator = normalized.indexOf('_');
        if(separator > 0){
            FileConfiguration byLanguage = languages.get(normalized.substring(0, separator));
            if(byLanguage != null){
                return byLanguage;
            }
        }
        return getDefaultLanguageConfig();
    }

    @SuppressWarnings("deprecation")
    private static String getLocale(Player player){
        return player.getLocale();
    }

    private FileConfiguration getDefaultLanguageConfig(){
        String defaultLanguage = plugin.getConfigsManager().getMainConfigManager().getDefaultLanguage();
        if(defaultLanguage != null){
            FileConfiguration language = languages.get(defaultLanguage.toLowerCase(Locale.ROOT).replace('-', '_'));
            if(language != null){
                return language;
            }
        }
        return configFile.getConfig();
    }

    public void saveConfig(){
        configFile.saveConfig();
    }

    public boolean reloadConfig(){
        if(!configFile.reloadConfig()){
            return false;
        }
        configure();
        return true;
    }

    public FileConfiguration getConfig(){
        return configFile.getConfig();
    }

    public void checkUpdate(){
        Path pathConfig = Paths.get(configFile.getRoute());
        try{
            String text = new String(Files.readAllBytes(pathConfig));
            if(!text.contains("commandPreviewOtherCorrect:")){
                getConfig().set("onlyPlayerCommand", "&cOnly a player can use this command.");
                getConfig().set("commandPreviewOtherCorrect", "&aPreviewing kit &7%kit% &ato &e%player%&a.");
                saveConfig();
            }
            if(!text.contains("kitResetCorrectAll:")){
                getConfig().set("kitResetCorrectAll", "&aKit &7%kit% &areset for &7all players&a!");
                saveConfig();
            }
            if(!text.contains("commandOpenError:")){
                getConfig().set("commandOpenError", "&cYou need to use: &7/kit open <inventory> <player>");
                getConfig().set("inventoryNotExists", "&cThat inventory doesn't exists.");
                saveConfig();
            }
            if(!text.contains("commandPreviewError:")){
                getConfig().set("commandPreviewError", "&cYou need to use: &7/kit preview <kit>");
                getConfig().set("kitPreviewDisabled", "&cKit preview is disabled.");
                saveConfig();
            }
            if(!text.contains("commandPreviewNoPermission:")){
                getConfig().set("commandPreviewNoPermission", "&cYou don't have permission to preview kits.");
                saveConfig();
            }
            if(!text.contains("pluginCriticalErrors:")){
                getConfig().set("pluginCriticalErrors", "&cThe plugin has detected some errors. Check them using &7/kit verify");
                saveConfig();
            }
            if(!text.contains("layoutSaved:")){
                getConfig().set("invalidKitName", "&cKit names can only contain letters, numbers, - and _ (max 48 characters).");
                getConfig().set("kitClaimInProgress", "&cYou are already claiming a kit, wait a moment.");
                getConfig().set("playerDataNotLoaded", "&cYour kit data is still loading, try again in a moment.");
                getConfig().set("layoutSaved", "&aYour personal layout for kit &7%kit% &awas saved.");
                getConfig().set("layoutReset", "&aYour personal layout for kit &7%kit% &awas reset to the default.");
                getConfig().set("layoutDisabled", "&cThe kit layout editor is disabled.");
                getConfig().set("layoutNoItems", "&cThis kit has no items you can arrange.");
                getConfig().set("layoutNoKitSelected", "&cOpen a kit first to edit its layout.");
                getConfig().set("commandLayoutError", "&cYou need to use: &7/kit layout <kit>");
                saveConfig();
            }
            if(!text.contains("kitResetAllKitsCorrect:")){
                getConfig().set("kitResetAllKitsCorrect", "&aAll kits reset for &7%player%&a!");
                getConfig().set("kitResetAllKitsCorrectAll", "&aAll kits reset for &7all players&a!");
                getConfig().set("commandResetError", "&cYou need to use: &7/kit reset <kit|*> <player|*>");
                saveConfig();
            }

        }catch(IOException error){
            plugin.getLogger().severe("Could not check messages.yml for updates: "+error);
        }
    }
}
