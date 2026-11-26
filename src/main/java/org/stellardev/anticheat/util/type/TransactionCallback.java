package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.data.PacketCallback;

public class TransactionCallback {
    private final short transactionId;
    private final PacketCallback<Short> callback;

    public TransactionCallback(short transactionId, PacketCallback<Short> callback) {
        this.transactionId = transactionId;
        this.callback = callback;
    }

    public boolean tryRun(short id) {
        if (this.transactionId == id && this.callback != null) {
            this.callback.handle(id);
            return true;
        } else {
            return false;
        }
    }

    public short getTransactionId() {
        return this.transactionId;
    }

    public PacketCallback<Short> getCallback() {
        return this.callback;
    }
}
