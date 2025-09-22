package me.candidate.miniproject.event.subscribe;

import com.google.common.collect.Maps;
import me.candidate.miniproject.MiniProjectPlugin;
import me.candidate.miniproject.scaffold.other.MessageHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionEvents implements Listener {

    private final MiniProjectPlugin plugin;

    public PlayerConnectionEvents(MiniProjectPlugin plugin) {
        this.plugin = plugin;
    }

    // This event is not on the main thread, thus we can safely get data without using a future
    @EventHandler
    public void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {

        var uuid = event.getUniqueId();

        try {
            var data = plugin.storageHandler().getData(uuid).get();

            if(data == null) {
                data = Maps.newHashMap();
            }

            plugin.storageHandler().playerData().put(uuid, data);

        } catch (Throwable throwable) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    MessageHandler.parse("<red>Something went wrong fetching your data!")
            );
            throwable.printStackTrace();
        }

    }

    // Double check here - Is their data present? If not, kick them!
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        var uuid = event.getPlayer().getUniqueId();

        if(plugin.storageHandler().getData(uuid) == null) {
            event.getPlayer().kick(MessageHandler.parse("<red>Something went wrong with your connection!"));
        }

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.storageHandler().playerData().remove(event.getPlayer().getUniqueId()); // Remove data for cleanup
    }

}
