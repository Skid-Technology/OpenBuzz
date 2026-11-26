package org.stellardev.anticheat.data.tracker;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.data.PacketCallback;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInTransaction;
import org.stellardev.anticheat.util.type.TransactionCallback;

public class ConnectionTracker extends DataTracker {
    private final Map<Short, Long> pendingTransactions = Collections.synchronizedMap(new LinkedHashMap<>());
    private final Queue<TransactionCallback> transactionCallbacks = new ConcurrentLinkedQueue<>();
    private long lastTransactionSentTime;
    private long lastTransactionReceivedTime;
    private long ping;
    private final Random random = new Random();
    private final short initialTransactionId = (short)(-this.random.nextInt(32767));
    private short lastReceivedTransactionId = this.initialTransactionId;
    private short lastSentTransactionId = (short)Math.min(this.initialTransactionId, -100);
    private int completedTransactions = 500;

    public ConnectionTracker(PlayerData data) {
        super(data);
        this.registerCallback(
            packet -> {
                long now = System.currentTimeMillis();
                short actionNumber = packet.getActionNumber();
                synchronized (this.pendingTransactions) {
                    if (this.pendingTransactions.containsKey(actionNumber)) {
                        long expectedId = ((Short)this.pendingTransactions.keySet().stream().findFirst().get()).shortValue();
                        if (actionNumber != expectedId) {
                            data.kick(
                                "Timed out (3 E: " + expectedId + " R: " + actionNumber + " C: " + this.lastReceivedTransactionId + " W:" + this.completedTransactions + ")"
                            );
                        }

                        long sentTime = (Long)this.pendingTransactions.remove(actionNumber);
                        this.lastReceivedTransactionId = actionNumber;
                        this.ping = now - sentTime;
                        this.lastTransactionReceivedTime = now;
                        this.completedTransactions++;
                    } else if (actionNumber < 0 && this.abs(this.lastSentTransactionId - actionNumber) <= 1000.0F) {
                        ConsoleCommandSender console = AntiCheat.getInstance().getServer().getConsoleSender();
                        String prefix = ChatColor.RED + "[Buzz]";
                        console.sendMessage(prefix + ChatColor.AQUA + " We detected unknown transaction packets, Buzz will attempt to not collide with them.");
                        console.sendMessage(prefix + ChatColor.DARK_AQUA + " Developer debug: " + String.format("B: %d EXT: %d", this.lastSentTransactionId, actionNumber));
                        this.lastSentTransactionId = (short)(this.lastSentTransactionId + 2500);
                        this.completedTransactions = 0;
                    }
                }

                synchronized (this.transactionCallbacks) {
                    this.transactionCallbacks.removeIf(callback -> callback.tryRun(actionNumber));
                }
            },
            WrappedPacketInTransaction.class
        );
    }

    public short nextTransactionId(boolean increment) {
        if (increment) {
            this.lastSentTransactionId++;
            if (this.lastSentTransactionId >= 0) {
                this.lastSentTransactionId = -32768;
            }

            return this.lastSentTransactionId;
        } else {
            short nextId = this.lastSentTransactionId;
            if (++nextId >= -100) {
                nextId = -32768;
            }

            return nextId;
        }
    }

    @Deprecated
    public short nextReceivedTransactionId() {
        short nextId = this.lastReceivedTransactionId;
        if (++nextId >= 0) {
            nextId = -32768;
        }

        return nextId;
    }

    public short incrementTransactionId() {
        return this.nextTransactionId(true);
    }

    public void onCurrentTransaction(PacketCallback<Short> callback) {
        if (this.lastReceivedTransactionId != this.lastSentTransactionId) {
            this.transactionCallbacks.add(new TransactionCallback(this.lastSentTransactionId, callback));
        } else {
            callback.handle((short)0);
        }
    }

    public void onNextTransaction(PacketCallback<Short> callback) {
        this.transactionCallbacks.add(new TransactionCallback(this.nextTransactionId(false), callback));
    }

    public synchronized void sendTransaction(PacketCallback<Short> callback) {
        try {
            long now = System.currentTimeMillis();
            short actionNumber = this.incrementTransactionId();
            this.transactionCallbacks.add(new TransactionCallback(actionNumber, callback));
            PacketContainer packet = new PacketContainer(Server.TRANSACTION);
            packet.getIntegers().write(0, 0);
            packet.getShorts().write(0, actionNumber);
            packet.getBooleans().write(0, false);
            this.lastTransactionSentTime = now;
            this.pendingTransactions.put(actionNumber, now);
            ProtocolLibrary.getProtocolManager().sendServerPacket(this.data.getPlayer(), packet);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send a transaction packet");
        }
    }

    public synchronized void sendPacketThenTransaction(PacketCallback<Short> callback, PacketContainer packet) {
        try {
            ProtocolLibrary.getProtocolManager().sendServerPacket(this.data.getPlayer(), packet, false);
        } catch (InvocationTargetException e) {
            throw new RuntimeException("Failed to send a packet-copy");
        }

        this.sendTransaction(callback);
    }

    public synchronized void sendPacketWithTransactions(PacketCallback<Short> beforeCallback, PacketContainer packet, PacketCallback<Short> afterCallback) {
        this.sendTransaction(beforeCallback);

        try {
            ProtocolLibrary.getProtocolManager().sendServerPacket(this.data.getPlayer(), packet, false);
        } catch (InvocationTargetException e) {
            throw new RuntimeException("Failed to send a packet-copy");
        }

        this.sendTransaction(afterCallback);
    }

    public Map<Short, Long> getPendingTransactions() {
        return this.pendingTransactions;
    }

    public long getLastTransactionSentTime() {
        return this.lastTransactionSentTime;
    }

    public long getLastTransactionReceivedTime() {
        return this.lastTransactionReceivedTime;
    }

    public long getPing() {
        return this.ping;
    }

    public short getLastReceivedTransactionId() {
        return this.lastReceivedTransactionId;
    }

    public short getLastSentTransactionId() {
        return this.lastSentTransactionId;
    }
}
