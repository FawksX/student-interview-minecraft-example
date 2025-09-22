package me.candidate.miniproject.command;

import me.candidate.miniproject.MiniProjectPlugin;
import me.candidate.miniproject.config.RewardsConfig;
import me.candidate.miniproject.gui.RewardsGui;
import me.candidate.miniproject.scaffold.command.AnnotationCommand;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;

public class RewardsCommand implements AnnotationCommand {

    private final MiniProjectPlugin plugin;

    public RewardsCommand(MiniProjectPlugin plugin) {
        this.plugin = plugin;
    }

    @Command("rewards")
    public void onCommand(Player player) {
        new RewardsGui(plugin, player, plugin.configScaffold().getConfig(RewardsConfig.class));
    }

}
