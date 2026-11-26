package org.stellardev.anticheat.packet.tracker;

import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.impl.client.ArmAnimationTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.BlockDigTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.BlockPlaceTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.EntityActionTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.FlyingTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.HeldItemSlotTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.TransactionTracker;
import org.stellardev.anticheat.packet.tracker.impl.client.UseEntityTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.AbilitiesTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.AttachEntityTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.EntityDestroyTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.EntityEffectTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.EntityLookTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.EntityTeleportTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.GameStateChangeTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.LoginTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.NamedEntitySpawnTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.PositionTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.RemoveEntityEffectTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.SpawnEntityTracker;
import org.stellardev.anticheat.packet.tracker.impl.server.UpdateAttributesTracker;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class PacketTrackerManager {
    private final PacketTracker<?>[] clientTrackers = new PacketTracker[256];
    private final PacketTracker<?>[] serverTrackers = new PacketTracker[256];

    private void register(PacketTracker<?> tracker) {
        tracker.getPacketIds().forEach(packetId -> {
            if (tracker.isServerBound()) {
                this.serverTrackers[packetId] = tracker;
            } else {
                this.clientTrackers[packetId] = tracker;
            }
        });
    }

    public PacketTrackerManager() {
        try {
            this.register(new ArmAnimationTracker());
            this.register(new BlockDigTracker());
            this.register(new BlockPlaceTracker());
            this.register(new EntityActionTracker());
            this.register(new FlyingTracker());
            this.register(new HeldItemSlotTracker());
            this.register(new TransactionTracker());
            this.register(new UseEntityTracker());
            this.register(new AbilitiesTracker());
            this.register(new AttachEntityTracker());
            this.register(new EntityEffectTracker());
            this.register(new EntityDestroyTracker());
            this.register(new EntityLookTracker());
            this.register(new SpawnEntityTracker());
            this.register(new EntityTeleportTracker());
            this.register(new GameStateChangeTracker());
            this.register(new LoginTracker());
            this.register(new NamedEntitySpawnTracker());
            this.register(new PositionTracker());
            this.register(new RemoveEntityEffectTracker());
            this.register(new UpdateAttributesTracker());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void handle(PlayerData data, int packetId, PacketWrapper packet, boolean clientBound, long timestamp) {
        PacketTracker<PacketWrapper> tracker = (PacketTracker<PacketWrapper>)(clientBound ? this.clientTrackers[packetId] : this.serverTrackers[packetId]);
        if (tracker != null) {
            tracker.handle(data, packet, timestamp);
        }
    }

    public PacketTracker<?>[] getClientTrackers() {
        return this.clientTrackers;
    }

    public PacketTracker<?>[] getServerTrackers() {
        return this.serverTrackers;
    }
}
