package me.candidate.miniproject.storage;

import com.google.common.collect.Maps;
import me.candidate.miniproject.MiniProjectPlugin;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class RewardsStorageHandler {

    private final MiniProjectPlugin plugin;

    private final Map<UUID, Map<String, Long>> playerData = Maps.newConcurrentMap();

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS player_rewards(
                uuid VARCHAR(36) NOT NULL,
                reward_id TEXT NOT NULL,
                redeemed BIGINT NOT NULL,
                PRIMARY KEY (uuid, reward_id)
            );
            """;

    private static final String INSERT_REWARD = """
            INSERT IGNORE INTO player_rewards (uuid, reward_id, redeemed)
            VALUES (?, ?, ?)
            """;

    private static final String GET_DATA = "SELECT * FROM player_rewards WHERE uuid = ?";

    public RewardsStorageHandler(MiniProjectPlugin plugin) {
        this.plugin = plugin;

        try (Connection connection = plugin.sqlScaffold().connection();
             PreparedStatement ps = connection.prepareStatement(CREATE_TABLE)) {

            ps.execute();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }

    }

    public boolean insert(Player player, String rewardId, long redeemed) {

        try (Connection connection = plugin.sqlScaffold().connection();
             PreparedStatement ps = connection.prepareStatement(INSERT_REWARD)) {

            ps.setString(1, player.getUniqueId().toString());
            ps.setString(2, rewardId);
            ps.setLong(3, redeemed);

            // Update the local cache
            if(ps.executeUpdate() == 1) {
                var pData = playerData.getOrDefault(player.getUniqueId(), new HashMap<>());
                pData.put(rewardId, redeemed);
                playerData.put(player.getUniqueId(), pData);
                return true;
            }

        } catch (SQLException exception) {
            return false;
        }

        return false;
    }

    public CompletableFuture<Map<String, Long>> getData(UUID player) {

        return CompletableFuture.supplyAsync(() -> {

            try (Connection connection = plugin.sqlScaffold().connection();
            PreparedStatement ps = connection.prepareStatement(GET_DATA)) {

                ps.setString(1, player.toString());

                ResultSet resultSet = ps.executeQuery();

                Map<String, Long> map = new HashMap<>();

                while (resultSet.next()) {
                    map.put(resultSet.getString("reward_id"), resultSet.getLong("redeemed"));
                }

                return map;

            } catch (SQLException exception) {
                exception.printStackTrace();
            }

            return null;

        });
    }

    public Boolean isOnCooldown(Player player, String rewardId) {

        return playerData.getOrDefault(player.getUniqueId(), Maps.newHashMap())
                .getOrDefault(rewardId, 0L) > System.currentTimeMillis();

    }

    public Map<UUID, Map<String, Long>> playerData() {
        return this.playerData;
    }

}
