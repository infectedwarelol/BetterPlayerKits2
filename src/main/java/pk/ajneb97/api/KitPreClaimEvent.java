package pk.ajneb97.api;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;
import pk.ajneb97.model.Kit;

public class KitPreClaimEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Kit kit;
    private final boolean fromCommand;
    private boolean cancelled;
    private String cancelMessage;

    public KitPreClaimEvent(@NotNull Player player, @NotNull Kit kit, boolean fromCommand) {
        super(player);
        this.kit = kit;
        this.fromCommand = fromCommand;
    }

    public @NotNull Kit getKit() {
        return kit;
    }

    public boolean isFromCommand() {
        return fromCommand;
    }

    public String getCancelMessage() {
        return cancelMessage;
    }

    public void setCancelMessage(String cancelMessage) {
        this.cancelMessage = cancelMessage;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
