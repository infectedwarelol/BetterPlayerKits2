package pk.ajneb97.utils;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import org.bukkit.inventory.ItemStack;

public final class PaperUtils {

    private PaperUtils() {
    }

    public static void setItemTooltipSplitLines(ItemStack item, boolean splitLines) {
        TooltipDisplay current = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        TooltipDisplay.Builder builder = TooltipDisplay.tooltipDisplay();
        if (current != null) {
            builder.hideTooltip(current.hideTooltip()).hiddenComponents(current.hiddenComponents());
        }
        item.setData(DataComponentTypes.TOOLTIP_DISPLAY, builder.splitLines(splitLines).build());
    }

    public static boolean getItemTooltipSplitLines(ItemStack item) {
        TooltipDisplay tooltipDisplay = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        return tooltipDisplay == null || tooltipDisplay.splitLines();
    }
}
