package pk.ajneb97.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.meta.ItemMeta;
import pk.ajneb97.PlayerKits2;
import pk.ajneb97.managers.InventoryRequirementsManager;
import pk.ajneb97.model.item.KitItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MiniMessageUtils {

    private static final Pattern LEGACY_HEX_PATTERN = Pattern.compile("[&\u00A7]#([a-fA-F0-9]{6})");
    private static final Pattern SPIGOT_HEX_PATTERN = Pattern.compile(
            "[&\u00A7][xX]((?:[&\u00A7][a-fA-F0-9]){6})");
    private static final Pattern LEGACY_CODE_PATTERN = Pattern.compile("[&\u00A7]([0-9a-fk-orA-FK-OR])");
    private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
            Map.entry('0', "<reset><black>"), Map.entry('1', "<reset><dark_blue>"),
            Map.entry('2', "<reset><dark_green>"), Map.entry('3', "<reset><dark_aqua>"),
            Map.entry('4', "<reset><dark_red>"), Map.entry('5', "<reset><dark_purple>"),
            Map.entry('6', "<reset><gold>"), Map.entry('7', "<reset><gray>"),
            Map.entry('8', "<reset><dark_gray>"), Map.entry('9', "<reset><blue>"),
            Map.entry('a', "<reset><green>"), Map.entry('b', "<reset><aqua>"),
            Map.entry('c', "<reset><red>"), Map.entry('d', "<reset><light_purple>"),
            Map.entry('e', "<reset><yellow>"), Map.entry('f', "<reset><white>"),
            Map.entry('k', "<obfuscated>"), Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"), Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"), Map.entry('r', "<reset>"));

    public static Component deserialize(String message) {
        return MiniMessage.miniMessage().deserialize(legacyToMiniMessage(message == null ? "" : message));
    }

    public static String legacyToMiniMessage(String message) {
        if (message.indexOf('&') < 0 && message.indexOf('\u00A7') < 0) {
            return message;
        }
        String converted = replaceAll(SPIGOT_HEX_PATTERN, message, matcher -> {
            StringBuilder hex = new StringBuilder(6);
            String digits = matcher.group(1);
            for (int index = 1; index < digits.length(); index += 2) {
                hex.append(digits.charAt(index));
            }
            return "<reset><#" + hex + ">";
        });
        converted = replaceAll(LEGACY_HEX_PATTERN, converted, matcher -> "<reset><#" + matcher.group(1) + ">");
        return replaceAll(LEGACY_CODE_PATTERN, converted,
                matcher -> LEGACY_TAGS.get(Character.toLowerCase(matcher.group(1).charAt(0))));
    }

    private static String replaceAll(Pattern pattern, String input, Function<Matcher, String> replacer) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return input;
        }
        StringBuilder builder = new StringBuilder(input.length() + 32);
        do {
            matcher.appendReplacement(builder, Matcher.quoteReplacement(replacer.apply(matcher)));
        } while (matcher.find());
        matcher.appendTail(builder);
        return builder.toString();
    }

    public static void messagePrefix(CommandSender sender, String message, boolean isPrefix, String prefix){
        if(isPrefix){
            sender.sendMessage(deserialize(prefix+message));
        }else{
            sender.sendMessage(deserialize(message));
        }
    }

    public static void title(Player player, String title, String subtitle, Integer fadeIn, Integer stay, Integer fadeOut){
        player.showTitle(Title.title(
                deserialize(title),deserialize(subtitle),
                fadeIn,stay,fadeOut
        ));
    }

    public static void actionbar(Player player, String message){
        player.sendActionBar(deserialize(message));
    }

    public static void message(Player player,String message){
        player.sendMessage(deserialize(message));
    }

    public static Inventory createInventory(InventoryHolder holder, int slots, String title){
        return Bukkit.createInventory(holder,slots, deserialize(title));
    }

    public static void setCommonItemName(KitItem commonItem, ItemMeta meta){
        Component displayName = meta.displayName();
        if(displayName != null){
            commonItem.setName(MiniMessage.miniMessage().serialize(displayName));
        }
    }

    public static void setCommonItemLore(List<String> lore, ItemMeta meta){
        for (Component line : getLore(meta)) {
            lore.add(MiniMessage.miniMessage().serialize(line));
        }
    }

    public static void setCommonItemNameLegacy(KitItem commonItem, ItemMeta meta){
        Component displayName = meta.displayName();
        if(displayName != null){
            commonItem.setName(LegacyComponentSerializer.legacyAmpersand().serialize(displayName));
        }
    }

    public static void setCommonItemLoreLegacy(List<String> lore, ItemMeta meta){
        for (Component line : getLore(meta)) {
            lore.add(LegacyComponentSerializer.legacyAmpersand().serialize(line));
        }
    }

    private static List<Component> getLore(ItemMeta meta){
        List<Component> lore = meta.lore();
        return lore != null ? lore : new ArrayList<>();
    }

    public static void setItemName(ItemMeta meta,String name){
        meta.displayName(deserialize(name).decoration(TextDecoration.ITALIC, false));
    }

    public static void setItemLore(ItemMeta meta, List<String> lore, Player player, PlayerKits2 plugin){
        List<Component> loreComponent = new ArrayList<>();
        for(String loreLine : lore) {
            String line = OtherUtils.replaceGlobalVariables(loreLine,player,plugin);
            loreComponent.add(deserialize(line).decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(loreComponent);
    }

    public static void setRequirementsMessage(ItemMeta meta, String kitName, Player player, InventoryRequirementsManager inventoryRequirementsManager){
        List<Component> newLore = new ArrayList<>();
        PlainTextComponentSerializer plainSerializer = PlainTextComponentSerializer.plainText();
        for(Component line : getLore(meta)){
            String plainText = plainSerializer.serialize(line);
            if(plainText.contains("%kit_requirements_message%")){
                List<String> message = inventoryRequirementsManager.replaceRequirementsMessageVariable(kitName,player);
                for(String m : message){
                    newLore.add(deserialize(m).decoration(TextDecoration.ITALIC, false));
                }
            }else{
                newLore.add(line);
            }
        }
        meta.lore(newLore);
    }
}
