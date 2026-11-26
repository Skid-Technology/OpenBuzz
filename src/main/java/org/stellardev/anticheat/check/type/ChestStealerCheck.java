package org.stellardev.anticheat.check.type;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutOpenWindow;

public abstract class ChestStealerCheck extends PacketCheck {
    private final List<Integer> delaySamples;
    private final List<Integer> clickedSlots;
    private final int sampleSize;
    private int ticksSinceLastClick;
    private int missClicks;
    private ItemStack lastClickedItem = new ItemStack(Material.AIR);

    public ChestStealerCheck(PlayerData data, int sampleSize) {
        super(data);
        this.sampleSize = sampleSize;
        this.delaySamples = new ArrayList<>(sampleSize);
        this.clickedSlots = new ArrayList<>();
    }

    protected int getSampleSize() {
        return this.sampleSize;
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInWindowClick) {
            WrappedPacketInWindowClick click = (WrappedPacketInWindowClick)packet;
            boolean validClick = click.getWindowId() > 0 && (click.getMode() == 2 || (click.getButton() == 0 || click.getButton() == 1) && click.getMode() == 1);
            if (!validClick) {
                return;
            }

            boolean validItem = click.getClickedItem() != null
                && click.getClickedItem().getType() != Material.AIR
                && !this.clickedSlots.contains(click.getSlot());
            if (!validItem) {
                this.missClicks++;
            } else {
                boolean sameItemFast = this.ticksSinceLastClick <= 0 && click.getClickedItem().getType() == this.lastClickedItem.getType();
                if (!sameItemFast && this.ticksSinceLastClick <= 25) {
                    this.clickedSlots.add(click.getSlot());
                    this.delaySamples.add(this.ticksSinceLastClick);
                    if (this.delaySamples.size() == this.sampleSize) {
                        this.handleSamples(this.delaySamples, this.missClicks);
                        this.delaySamples.clear();
                        this.missClicks = 0;
                    }
                }
            }

            if (click.getClickedItem() != null) {
                this.lastClickedItem = click.getClickedItem();
            }

            this.ticksSinceLastClick = 0;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceLastClick++;
        } else if (packet instanceof WrappedPacketOutOpenWindow) {
            this.clickedSlots.clear();
        }
    }

    public abstract void handleSamples(List<Integer> delaySamples, Integer missClicks);

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
