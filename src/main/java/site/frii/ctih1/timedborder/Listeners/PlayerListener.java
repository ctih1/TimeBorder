package site.frii.ctih1.timedborder.Listeners;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import site.frii.ctih1.timedborder.Timedborder;

public class PlayerListener implements Listener {
    static Timedborder instance = Timedborder.getInstance();

    @EventHandler
    public void PlayerBedEvent(PlayerBedEnterEvent event) {
        if(event.getBedEnterResult() == PlayerBedEnterEvent.BedEnterResult.OK) {
            instance.addSleepingPlayer(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void PlayerBedLeaveEvent(PlayerBedLeaveEvent event) {
        instance.removePlayerSleeping(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void PlayerLeaveEvent(PlayerQuitEvent event) {
        instance.removePlayerSleeping(event.getPlayer().getUniqueId());
    }
}
