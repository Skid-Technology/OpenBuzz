package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedAttribute;
import java.util.List;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutUpdateAttributes extends PacketWrapper {
    private int entityId;
    private List<WrappedAttribute> attributes;

    @Override
    public void read(PacketEvent event, PacketContainer container) {
        this.entityId = container.getIntegers().read(0);
        this.attributes = container.getAttributeCollectionModifier().read(0);
    }

    public int getEntityId() {
        return this.entityId;
    }

    public List<WrappedAttribute> getAttributes() {
        return this.attributes;
    }
}
