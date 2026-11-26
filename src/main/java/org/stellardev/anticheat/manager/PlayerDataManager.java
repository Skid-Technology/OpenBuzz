package org.stellardev.anticheat.manager;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.data.PlayerData;

public class PlayerDataManager {
    private final Map<UUID, PlayerData> playerDataMap = Collections.synchronizedMap(new HashMap<>());

    public void addPlayer(Player player) {
        this.playerDataMap.put(player.getUniqueId(), new PlayerData(player));
    }

    public PlayerData getPlayerData(Player player) {
        return this.playerDataMap.get(player.getUniqueId()) == null && player.hasMetadata("NPC")
            ? null
            : this.playerDataMap.computeIfAbsent(player.getUniqueId(), uuid -> new PlayerData(player));
    }

    public PlayerData getPlayerData(int entityId) {
        return this.playerDataMap.values().stream().filter(data -> data.getPlayer().getEntityId() == entityId).findFirst().orElse(null);
    }

    public Collection<PlayerData> getAllPlayerData() {
        return this.playerDataMap.values();
    }

    public void removePlayer(Player player) {
        this.playerDataMap.remove(player.getUniqueId());
    }

    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return predicate.negate();
    }
}
