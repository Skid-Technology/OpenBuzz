package org.stellardev.anticheat.check;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.type.BlockPlaceCheck;
import org.stellardev.anticheat.check.type.MotionCheck;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;

public class CheckHolder {
    public static final int PACKET = 0;
    public static final int POSITION = 1;
    public static final int MOTION = 2;
    public static final int ROTATION = 3;
    public static final int BLOCK_PLACE = 4;
    private final List<Check<?>> allChecks = new ArrayList<>();
    private final List<PacketCheck> packetChecks = new ArrayList<>();
    private final List<PositionCheck> positionChecks = new ArrayList<>();
    private final List<MotionCheck> motionChecks = new ArrayList<>();
    private final List<RotationCheck> rotationChecks = new ArrayList<>();
    private final List<BlockPlaceCheck> blockPlaceChecks = new ArrayList<>();

    public CheckHolder(PlayerData data) {
        CheckManager.CHECK_CONSTRUCTORS.forEach(constructor -> {
            try {
                Check<?> check = constructor.newInstance(data);
                if (data != null) {
                    Check<?> globalCheck = AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder().getCheck(check.getClass());
                    check.setEnabled(globalCheck.isEnabled());
                    check.setPunishable(globalCheck.isPunishable());
                    check.setMaxVl(globalCheck.getMaxVl());
                    check.setPunishType(globalCheck.getPunishType());
                }

                if (!check.canRegister()) {
                    return;
                }

                switch (check.getCategoryId()) {
                    case PACKET:
                        this.packetChecks.add((PacketCheck)check);
                        break;
                    case POSITION:
                        this.positionChecks.add((PositionCheck)check);
                        break;
                    case MOTION:
                        this.motionChecks.add((MotionCheck)check);
                        break;
                    case ROTATION:
                        this.rotationChecks.add((RotationCheck)check);
                        break;
                    case BLOCK_PLACE:
                        this.blockPlaceChecks.add((BlockPlaceCheck)check);
                        break;
                }

                this.allChecks.add(check);
            } catch (InstantiationException | InvocationTargetException | IllegalAccessException ex) {
                ex.printStackTrace();
            }
        });
    }

    @SuppressWarnings("unchecked")
    public <T extends Check<?>> T getCheck(Class<T> clazz) {
        return (T)this.allChecks.stream().filter(check -> check.getClass() == clazz).findFirst().orElse(null);
    }

    public List<Check<?>> getAllChecks() {
        return this.allChecks;
    }

    public List<PacketCheck> getPacketChecks() {
        return this.packetChecks;
    }

    public List<PositionCheck> getPositionChecks() {
        return this.positionChecks;
    }

    public List<MotionCheck> getMotionChecks() {
        return this.motionChecks;
    }

    public List<RotationCheck> getRotationChecks() {
        return this.rotationChecks;
    }

    public List<BlockPlaceCheck> getBlockPlaceChecks() {
        return this.blockPlaceChecks;
    }
}
