package pk.ajneb97.managers;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import pk.ajneb97.api.PlayerKitsAPI;
import pk.ajneb97.utils.MiniMessageUtils;
import pk.ajneb97.utils.OtherUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessagesManager {

	private static final Pattern AMPERSAND_HEX_PATTERN = Pattern.compile("&#([a-fA-F0-9]{6})");
	private static final Pattern BARE_HEX_PATTERN = Pattern.compile("(?<![&a-fA-F0-9])#([a-fA-F0-9]{6})(?![a-fA-F0-9])");

	private String timeSeconds;
	private String timeMinutes;
	private String timeHours;
	private String timeDays;
	private String requirementsMessageStatusSymbolTrue;
	private String requirementsMessageStatusSymbolFalse;
	private String cooldownPlaceholderReady;
	private String prefix;

	public String getTimeSeconds() {
		return timeSeconds;
	}

	public void setTimeSeconds(String timeSeconds) {
		this.timeSeconds = timeSeconds;
	}

	public String getTimeMinutes() {
		return timeMinutes;
	}

	public void setTimeMinutes(String timeMinutes) {
		this.timeMinutes = timeMinutes;
	}

	public String getTimeHours() {
		return timeHours;
	}

	public void setTimeHours(String timeHours) {
		this.timeHours = timeHours;
	}

	public String getTimeDays() {
		return timeDays;
	}

	public void setTimeDays(String timeDays) {
		this.timeDays = timeDays;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	public String getRequirementsMessageStatusSymbolTrue() {
		return requirementsMessageStatusSymbolTrue;
	}

	public void setRequirementsMessageStatusSymbolTrue(String requirementsMessageStatusSymbolTrue) {
		this.requirementsMessageStatusSymbolTrue = requirementsMessageStatusSymbolTrue;
	}

	public String getRequirementsMessageStatusSymbolFalse() {
		return requirementsMessageStatusSymbolFalse;
	}

	public void setRequirementsMessageStatusSymbolFalse(String requirementsMessageStatusSymbolFalse) {
		this.requirementsMessageStatusSymbolFalse = requirementsMessageStatusSymbolFalse;
	}

	public String getCooldownPlaceholderReady() {
		return cooldownPlaceholderReady;
	}

	public void setCooldownPlaceholderReady(String cooldownPlaceholderReady) {
		this.cooldownPlaceholderReady = cooldownPlaceholderReady;
	}

	public void sendMessage(CommandSender sender, String message, boolean prefix){
		if(message != null && !message.isEmpty()){
			if(PlayerKitsAPI.getPlugin().getConfigsManager().getMainConfigManager().isUseMiniMessage()){
				MiniMessageUtils.messagePrefix(sender,message,prefix,this.prefix);
			}else{
				if(prefix){
					sender.sendMessage(getLegacyColoredMessage(this.prefix+message));
				}else{
					sender.sendMessage(getLegacyColoredMessage(message));
				}
			}
		}
	}

	public static String getMessage(FileConfiguration config, String path) {
		String message = config.getString(path);
		return message != null ? message : "";
	}

	@SuppressWarnings("deprecation")
	public static String getLegacyColoredMessage(String message) {
		if(message == null){
			return "";
		}
		if(OtherUtils.isNew()) {
			message = replaceHexColors(AMPERSAND_HEX_PATTERN, message);
			message = replaceHexColors(BARE_HEX_PATTERN, message);
		}
		return ChatColor.translateAlternateColorCodes('&', message);
	}

	private static String replaceHexColors(Pattern pattern, String message) {
		Matcher matcher = pattern.matcher(message);
		if(!matcher.find()){
			return message;
		}
		StringBuilder builder = new StringBuilder(message.length() + 32);
		do {
			matcher.appendReplacement(builder, Matcher.quoteReplacement(ChatColor.of("#" + matcher.group(1)).toString()));
		} while(matcher.find());
		matcher.appendTail(builder);
		return builder.toString();
	}
}
