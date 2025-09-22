package me.candidate.miniproject.config;

import com.google.common.collect.Maps;
import me.candidate.miniproject.MiniProjectPlugin;
import me.candidate.miniproject.scaffold.other.Stack;
import me.candidate.miniproject.scaffold.other.TimeUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.List;

@ConfigSerializable
public class RewardItem {
    private final Material item;
    private final String name;
    private final List<String> lore;
    private final boolean glow;

    public RewardItem(Material item, String name, List<String> lore, boolean glow) {
        this.item = item;
        this.name = name;
        this.lore = lore;
        this.glow = glow;
    }

    public RewardItem() {
        this(Material.CHEST, "<red>Test Reward", List.of("<red>Test Lore"), false);
    }

    public ItemStack getItem(MiniProjectPlugin plugin, Player player, String rewardIdentifier) {
        String cooldown = "Claim now!";
        Long timeout = plugin.storageHandler()
                .playerData()
                .getOrDefault(player.getUniqueId(), Maps.newHashMap())
                .getOrDefault(rewardIdentifier, null);

        if (timeout != null) {
            cooldown = TimeUtil.convertMillisecondsToHMmSs(timeout - System.currentTimeMillis());
        }

        Stack stack = Stack.of(this.item)
                .name(name, "time", cooldown)
                .lore(lore, "time", cooldown);

        if (glow) {
            stack.enchant(Enchantment.POWER, 1);
            stack.itemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        return stack.getStack();
    }

    // Getters
    public Material getItem() {
        return item;
    }

    public String getName() {
        return name;
    }

    public List<String> getLore() {
        return lore;
    }

    public boolean isGlow() {
        return glow;
    }
}