package pk.ajneb97.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachmentInfo;
import pk.ajneb97.PlayerKits2;
import pk.ajneb97.model.Kit;

import java.util.Locale;


public class PlayerUtils {

    public static ItemStack[] getAllInventoryContents(Player player){
        ServerVersion serverVersion = PlayerKits2.serverVersion;
        if(!serverVersion.serverVersionGreaterEqualThan(serverVersion,ServerVersion.v1_9_R1)) {
            ItemStack[] contents = new ItemStack[40];

            int slot = 0;
            ItemStack[] normalContents = player.getInventory().getContents();
            for(ItemStack item : normalContents){
                contents[slot] = item;
                slot++;
            }
            ItemStack[] armorContents = player.getInventory().getArmorContents();
            for(ItemStack item : armorContents){
                contents[slot] = item;
                slot++;
            }
            return contents;
        }else {
            return player.getInventory().getContents();
        }
    }

    public static int getUsedSlots(Player player){

        ServerVersion serverVersion = PlayerKits2.serverVersion;
        ItemStack[] contents = serverVersion.serverVersionGreaterEqualThan(serverVersion,ServerVersion.v1_9_R1)
                ? player.getInventory().getStorageContents() : player.getInventory().getContents();

        int usedSlots = 0;
        for(ItemStack content : contents) {
            if(content != null && !content.getType().equals(Material.AIR)) {
                usedSlots++;
            }
        }

        return usedSlots;
    }

    public static boolean isPlayerKitsAdmin(CommandSender sender){
        return sender.hasPermission("playerkits.admin");
    }

    private static final String KIT_COOLDOWN_PERMISSION_PREFIX = "playerkits.kitcooldown.";

    public static long getKitCooldownSeconds(Player player, Kit kit){
        String prefix = KIT_COOLDOWN_PERMISSION_PREFIX + kit.getName().toLowerCase(Locale.ROOT) + ".";
        long lowestSeconds = -1;
        for(PermissionAttachmentInfo info : player.getEffectivePermissions()){
            if(!info.getValue()){
                continue;
            }
            String permission = info.getPermission().toLowerCase(Locale.ROOT);
            if(!permission.startsWith(prefix)){
                continue;
            }
            long seconds = parseDurationSeconds(permission.substring(prefix.length()));
            if(seconds >= 0 && (lowestSeconds < 0 || seconds < lowestSeconds)){
                lowestSeconds = seconds;
            }
        }
        return lowestSeconds >= 0 ? lowestSeconds : kit.getCooldown();
    }

    static long parseDurationSeconds(String duration){
        if(duration.isEmpty()){
            return -1;
        }
        char unit = duration.charAt(duration.length() - 1);
        long multiplier = switch(unit){
            case 's' -> 1L;
            case 'm' -> 60L;
            case 'h' -> 3600L;
            case 'd' -> 86400L;
            case 'w' -> 604800L;
            default -> Character.isDigit(unit) ? 1L : -1L;
        };
        if(multiplier < 0){
            return -1;
        }
        String number = Character.isDigit(unit) ? duration : duration.substring(0, duration.length() - 1);
        try{
            long value = Long.parseLong(number);
            return value < 0 ? -1 : Math.multiplyExact(value, multiplier);
        }catch(NumberFormatException | ArithmeticException exception){
            return -1;
        }
    }

    public static boolean lacksCooldownBypassPermission(CommandSender sender){
        return !sender.hasPermission("playerkits.bypass.cooldown");
    }

    public static boolean lacksOneTimeBypassPermission(CommandSender sender){
        return !sender.hasPermission("playerkits.bypass.onetime");
    }

    public static boolean passCondition(Player player,String condition) {
        if(condition == null){
            return false;
        }

        String[] sep = condition.split(" ");
        if(sep.length < 3){
            return false;
        }

        String variable = PlaceholderAPI.setPlaceholders(player, sep[0]);
        String conditional = sep[1];

        String separator = " "+conditional+" ";
        int index = condition.indexOf(separator);
        if(index < 0){
            return false;
        }
        String value = condition.substring(index+separator.length());

        switch(conditional){
            case "==":
                return value.equals(variable);
            case "!=":
                return !value.equals(variable);
            case ">=":
            case "<=":
            case ">":
            case "<":
                break;
            default:
                return false;
        }

        double valueFinal;
        double valueFinalVariable;
        try {
            valueFinal = Double.parseDouble(value.trim());
            valueFinalVariable = Double.parseDouble(variable.trim());
        }catch(NumberFormatException error) {
            return false;
        }

        return switch(conditional){
            case ">=" -> valueFinalVariable >= valueFinal;
            case "<=" -> valueFinalVariable <= valueFinal;
            case ">" -> valueFinalVariable > valueFinal;
            case "<" -> valueFinalVariable < valueFinal;
            default -> false;
        };
    }

}
