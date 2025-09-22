package me.candidate.miniproject.config;

import me.candidate.miniproject.scaffold.other.FancyMessage;
import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

@ConfigSerializable
public class RewardsConfig {
    private final FancyMessage playerHasRewardsMessage;
    private final List<Reward> rewards;
    private final int guiSize;
    private final String guiTitle;

    public RewardsConfig(FancyMessage playerHasRewardsMessage, List<Reward> rewards, int guiSize, String guiTitle) {
        this.playerHasRewardsMessage = playerHasRewardsMessage;
        this.rewards = rewards;
        this.guiSize = guiSize;
        this.guiTitle = guiTitle;
    }

    public RewardsConfig() {
        this(
                new FancyMessage("<green>You have mail waiting for you at the postman!"),
                List.of(
                        new Reward(
                                "test2",
                                1,
                                "reward.test2",
                                Duration.of(30, ChronoUnit.DAYS).toSeconds(),
                                new RewardItem(
                                        Material.GRASS_BLOCK,
                                        "<green><bold><underlined>Available Mail!",
                                        List.of(
                                                "<yellow>Gives you the following items:",
                                                "<yellow>- <green>1 <yellow>Pixelmon Mail",
                                                "<yellow>Plus a chance for Diamond or Iron Ingots!",
                                                "<green>Click to redeem!"
                                        ),
                                        false
                                ),
                                new RewardItem(
                                        Material.GRASS_BLOCK,
                                        "<red><bold><underlined>Unavailable Mail!",
                                        List.of(
                                                "<yellow>Gives you the following items:",
                                                "<yellow>- <green>1 <yellow>Pixelmon Mail",
                                                "<yellow>Plus a chance for Diamond or Iron Ingots!",
                                                "<green>Available in: <red><time>"
                                        ),
                                        false
                                ),
                                new RewardItem(
                                        Material.GRASS_BLOCK,
                                        "<gray><bold><underlined>Not Unlocked!",
                                        List.of(
                                                "<gray>You have not yet unlocked this mail!",
                                                "<gray>You must have the <aqua>Pro</aqua> rank for this mail!"
                                        ),
                                        false
                                ),
                                new FancyMessage("<green>You have received <yellow><amount> <green>Pixelmon Mail(s)!"),
                                List.of()
                        )
                ),
                9,
                "Mail"
        );
    }

    // Getters
    public FancyMessage getPlayerHasRewardsMessage() {
        return playerHasRewardsMessage;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getGuiSize() {
        return guiSize;
    }

    public String getGuiTitle() {
        return guiTitle;
    }
}