package org.stellardev.anticheat.data.tracker;

import org.stellardev.anticheat.data.PacketCallback;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.util.math.MathUtil;

public abstract class DataTracker implements MathUtil {
    protected final PlayerData data;
    private final PacketCallback<?>[] callbacks = new PacketCallback[10];
    private int callbackIndex;

    public <T extends PacketWrapper> void registerCallback(PacketCallback<T> callback, Class<T> packetClass) {
        this.callbacks[this.callbackIndex++] = callback;
    }

    @SuppressWarnings("unchecked")
    public void dispatchCallback(int index, PacketWrapper packet) {
        ((PacketCallback<PacketWrapper>)this.callbacks[index]).handle(packet);
    }

    public DataTracker(PlayerData data) {
        this.data = data;
    }

    public PacketCallback<?>[] getCallbacks() {
        return this.callbacks;
    }
}
