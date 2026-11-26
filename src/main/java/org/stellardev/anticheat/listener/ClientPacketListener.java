package org.stellardev.anticheat.listener;

import com.comphenix.net.sf.cglib.proxy.Factory;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Client;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.data.tracker.MovementTracker;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class ClientPacketListener extends PacketAdapter {
    private final AntiCheat plugin = AntiCheat.getInstance();

    public ClientPacketListener() {
        super(
            AntiCheat.getInstance().getPlugin(),
            ListenerPriority.HIGH,
            Client.getInstance().values().stream().filter(PacketType::isSupported).toArray(PacketType[]::new)
        );
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        long timestamp = System.currentTimeMillis();
        if (this.plugin.isLegacy17()) {
            if (event.getPlayer() instanceof Factory) {
                return;
            }
        } else if (event.isPlayerTemporary()) {
            return;
        }

        PacketWrapper wrapper = this.plugin.getPacketWrapperManager().wrap(true, event);
        if (wrapper != null && event.getPlayer() != null) {
            PlayerData data = this.plugin.getPlayerDataManager().getPlayerData(event.getPlayer());
            if (data != null) {
                MovementTracker movementTracker = data.getMovementTracker();
                this.plugin.getPacketTrackerManager().handle(data, event.getPacketType().getCurrentId(), wrapper, true, timestamp);
                data.getCheckHolder().getPacketChecks().forEach(check -> {
                    if (check.isEnabled()) {
                        check.handle(wrapper, timestamp);
                    }
                });
                if (data.isCancelNextPacket()) {
                    data.setCancelNextPacket(false);
                    event.setCancelled(true);
                }
            }
        }
    }
}
