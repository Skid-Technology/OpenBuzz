package org.stellardev.anticheat.check.type;

import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

public abstract class DualAutoClickerCheck extends PacketCheck {
    private final List<Integer> deltaSamples;
    private final List<Integer> rawSamples;
    private final int sampleSize;
    private boolean ignoreZeroDelays = true;
    private boolean requireCombat = false;
    private boolean ignoreNextClick;
    private boolean placedBlock;
    public boolean contributesToScore = false;
    private Integer lastTicks;
    private int ticksSinceLastClick;

    public DualAutoClickerCheck(PlayerData data, int sampleSize) {
        super(data);
        this.sampleSize = sampleSize;
        this.rawSamples = new ArrayList<>(sampleSize);
        this.deltaSamples = new ArrayList<>(sampleSize);
    }

    public DualAutoClickerCheck(PlayerData data, int sampleSize, boolean ignoreZeroDelays) {
        this(data, sampleSize);
        this.ignoreZeroDelays = ignoreZeroDelays;
    }

    public DualAutoClickerCheck(PlayerData data, int sampleSize, boolean ignoreZeroDelays, boolean requireCombat) {
        this(data, sampleSize, ignoreZeroDelays);
        this.requireCombat = requireCombat;
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInArmAnimation) {
            if (this.actionTracker.isDigging() || this.actionTracker.getLastDigTicks() <= 6 || this.placedBlock) {
                return;
            }

            if (this.requireCombat && this.actionTracker.getLastAttackTicks() > 600) {
                return;
            }

            if (this.lastTicks != null && this.lastTicks < 10 && this.ticksSinceLastClick < 10) {
                if (this.ignoreNextClick) {
                    this.ticksSinceLastClick = 0;
                    this.ignoreNextClick = false;
                    return;
                }

                if (this.ticksSinceLastClick == 0 && this.ignoreZeroDelays) {
                    return;
                }

                this.deltaSamples.add(this.ticksSinceLastClick - this.lastTicks);
                this.rawSamples.add(this.ticksSinceLastClick);
                if (this.deltaSamples.size() == this.sampleSize) {
                    this.handleSamples(this.deltaSamples, this.rawSamples);
                    this.deltaSamples.clear();
                }
            }

            this.lastTicks = this.ticksSinceLastClick;
            this.ticksSinceLastClick = 0;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceLastClick++;
            this.placedBlock = false;
        } else if (packet instanceof WrappedPacketInBlockDig && ((WrappedPacketInBlockDig)packet).getAction() == PlayerDigAction.RELEASE_USE_ITEM) {
            this.ignoreNextClick = true;
        } else if (packet instanceof WrappedPacketInBlockPlace) {
            this.placedBlock = true;
        }
    }

    public abstract void handleSamples(List<Integer> deltaSamples, List<Integer> rawSamples);

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
