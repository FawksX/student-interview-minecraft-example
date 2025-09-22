package me.candidate.miniproject.gui;

import dev.triumphteam.gui.components.GuiType;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.candidate.miniproject.MiniProjectPlugin;
import me.candidate.miniproject.config.Reward;
import me.candidate.miniproject.config.RewardsConfig;
import me.candidate.miniproject.scaffold.other.MessageHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class RewardsGui {

    private final MiniProjectPlugin plugin;

    public RewardsGui(MiniProjectPlugin plugin, Player player, RewardsConfig config) {
        this.plugin = plugin;

        Gui gui = Gui.gui()
                .type(GuiType.CHEST)
                .title(MessageHandler.parse(config.getGuiTitle()))
                .disableAllInteractions()
                .create();

        for(Reward reward : config.getRewards()) {
            gui.addItem(create(player, reward));
        }

        gui.open(player);

    }

    public GuiItem create(Player player, Reward reward) {

        return new GuiItem(reward.getItem(plugin, player), action -> {

            if(!player.hasPermission(reward.getPermission()) || plugin.storageHandler().isOnCooldown(player, reward.getId())) {
                return;
            }

            // Async for storage
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                var result = plugin.storageHandler().insert(player, reward.getId(), System.currentTimeMillis()); // This also updates the cache

                if(!result) {
                    return; // bad sql send, no rewards given
                }

                // Back to main thread
                Bukkit.getScheduler().runTask(plugin, () -> {
                    for(String cmd : reward.getCommands()) {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                    }

                    player.closeInventory();
                    reward.getGiveMessage().send(player);

                });
            });

        });

    }

}
