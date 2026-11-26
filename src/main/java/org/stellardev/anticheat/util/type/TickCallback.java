package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.data.PacketCallback;

public class TickCallback {
    private final int targetTick;
    private final PacketCallback<Integer> callback;

    public TickCallback(int targetTick, PacketCallback<Integer> callback) {
        this.targetTick = targetTick;
        this.callback = callback;
    }

    public boolean tryRun(int currentTick) {
        if (this.targetTick == currentTick) {
            this.callback.handle(currentTick);
            return true;
        } else {
            return false;
        }
    }

    public int getTargetTick() {
        return this.targetTick;
    }

    public PacketCallback<Integer> getCallback() {
        return this.callback;
    }
}
