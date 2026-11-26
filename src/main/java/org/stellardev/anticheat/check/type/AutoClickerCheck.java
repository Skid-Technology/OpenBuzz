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

public abstract class AutoClickerCheck extends PacketCheck {
    private final List<Integer> samples;
    private final int sampleSize;
    private boolean ignoreZeroDelays = true;
    private boolean requireCombat = false;
    private boolean ignoreNextClick;
    private boolean placedBlock;
    public boolean contributesToScore = false;
    private int ticksSinceLastClick;

    public AutoClickerCheck(PlayerData data, int sampleSize) {
        super(data);
        this.sampleSize = sampleSize;
        this.samples = new ArrayList<>(sampleSize);
    }

    public AutoClickerCheck(PlayerData data, int sampleSize, boolean ignoreZeroDelays) {
        this(data, sampleSize);
        this.ignoreZeroDelays = ignoreZeroDelays;
    }

    public AutoClickerCheck(PlayerData data, int sampleSize, boolean ignoreZeroDelays, boolean requireCombat) {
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

            if (this.ticksSinceLastClick < 10) {
                if (this.ignoreNextClick) {
                    this.ticksSinceLastClick = 0;
                    this.ignoreNextClick = false;
                    return;
                }

                if (this.ticksSinceLastClick == 0 && this.ignoreZeroDelays) {
                    return;
                }

                this.samples.add(this.ticksSinceLastClick);
                if (this.samples.size() == this.sampleSize) {
                    this.handleSamples(this.samples);
                    this.samples.clear();
                }
            }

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

    public abstract void handleSamples(List<Integer> samples);

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
