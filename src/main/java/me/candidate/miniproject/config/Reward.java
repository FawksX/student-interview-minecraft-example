package me.candidate.miniproject.config;

import me.candidate.miniproject.MiniProjectPlugin;
import me.candidate.miniproject.scaffold.other.FancyMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

@ConfigSerializable
public class Reward {
    private String id;
    private int slot;
    private String permission;
    private long cooldownInSeconds;
    private RewardItem availableItem;
    private RewardItem unavailableItem;
    private RewardItem noPermissionItem;
    private FancyMessage giveMessage;
    private List<String> commands;

    public Reward(String id, int slot, String permission, long cooldownInSeconds,
                  RewardItem availableItem, RewardItem unavailableItem, RewardItem noPermissionItem,
                  FancyMessage giveMessage, List<String> commands) {
        this.id = id;
        this.slot = slot;
        this.permission = permission;
        this.cooldownInSeconds = cooldownInSeconds;
        this.availableItem = availableItem;
        this.unavailableItem = unavailableItem;
        this.noPermissionItem = noPermissionItem;
        this.giveMessage = giveMessage;
        this.commands = commands;
    }

    public Reward() {
        this(
                "test",
                0,
                "reward.test",
                Duration.of(1, ChronoUnit.DAYS).getSeconds(),
                new RewardItem(
                        Material.STONE,
                        "<green><bold><underlined>Available Mail!",
                        List.of(
                                "<yellow>Gives you the following items:",
                                "<yellow>- <green>1 <yellow>Pixelmon Mail",
                                "<green>Click to redeem!"
                        ),
                        false
                ),
                new RewardItem(
                        Material.STONE,
                        "<red><bold><underlined>Unavailable Mail!",
                        List.of(
                                "<yellow>Gives you the following items:",
                                "<yellow>- <green>1 <yellow>Pixelmon Mail",
                                "<green>Available in: <red><time>"
                        ),
                        false
                ),
                new RewardItem(
                        Material.STONE,
                        "<gray><bold><underlined>Not Unlocked!",
                        List.of(
                                "<gray>You have not yet unlocked this mail!",
                                "<gray>You must have the <aqua>Pro</aqua> rank for this mail!"
                        ),
                        false
                ),
                new FancyMessage("<green>You have received <yellow><amount> <green>Pixelmon Mail(s)!"),
                List.of()
        );
    }

    public ItemStack getItem(MiniProjectPlugin plugin, Player player) {
        if (!player.hasPermission(permission)) {
            return noPermissionItem.getItem(plugin, player, id);
        }

        boolean onCooldown = plugin.storageHandler().isOnCooldown(player, id);

        if (!onCooldown) {
            return availableItem.getItem(plugin, player, id);
        }

        return unavailableItem.getItem(plugin, player, id);
    }

    // Getters and setters
    public String getId() { return id; }

    public int getSlot() { return slot; }

    public String getPermission() { return permission; }

    public FancyMessage getGiveMessage() { return giveMessage; }

    public List<String> getCommands() { return commands; }
}