package org.stellardev.anticheat.packet.tracker;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Client;
import com.comphenix.protocol.PacketType.Play.Server;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public abstract class PacketTracker<T extends PacketWrapper> {
    protected static final Client CLIENT = Client.getInstance();
    protected static final Server SERVER = Server.getInstance();
    private final List<Integer> packetIds;
    private boolean serverBound;

    public PacketTracker(PacketType... packetTypes) {
        this.packetIds = Arrays.stream(packetTypes)
            .sorted(Comparator.comparingInt(PacketType::getCurrentId))
            .map(PacketType::getCurrentId)
            .collect(Collectors.toCollection(ArrayList::new));
    }

    public abstract void handle(PlayerData data, T packet, long timestamp);

    public List<Integer> getPacketIds() {
        return this.packetIds;
    }

    public boolean isServerBound() {
        return this.serverBound;
    }

    public void setServerBound(boolean serverBound) {
        this.serverBound = serverBound;
    }
}
