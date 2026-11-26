package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftVersion;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInCustomPayload extends PacketWrapper {
    private static Method BYTE_BUF_ARRAY;
    private static Method BYTE_BUF_READABLE_BYTES;
    private static Method BYTE_BUF_READ_BYTES;
    private static Method UNPOOLED_COPIED_BUFFER;
    private String channel;
    private String payload;

    @Override
    public void read(PacketEvent event, PacketContainer container) {
        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.BEE_UPDATE)) {
            this.channel = container.getMinecraftKeys().read(0).getKey();
        } else {
            this.channel = container.getStrings().read(0);
        }

        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
            try {
                Object buffer = UNPOOLED_COPIED_BUFFER.invoke(null, container.getModifier().readSafely(1));
                byte[] bytes = new byte[(Integer)BYTE_BUF_READABLE_BYTES.invoke(buffer)];
                BYTE_BUF_READ_BYTES.invoke(buffer, bytes);
                this.payload = new String(bytes);
            } catch (IllegalAccessException | InvocationTargetException ex) {
                ex.printStackTrace();
            }
        } else {
            try {
                if (LEGACY_1_7) {
                    this.payload = new String(container.getByteArrays().read(0));
                } else {
                    this.payload = new String((byte[])BYTE_BUF_ARRAY.invoke(container.getModifier().readSafely(1)));
                }
            } catch (IllegalAccessException | InvocationTargetException ex) {
                ex.printStackTrace();
            }
        }
    }

    public String getChannel() {
        return this.channel;
    }

    public String getPayload() {
        return this.payload;
    }

    static {
        try {
            if (!LEGACY_1_7) {
                Class<?> byteBufClass = Class.forName("io.netty.buffer.ByteBuf");
                BYTE_BUF_ARRAY = byteBufClass.getMethod("array");
                UNPOOLED_COPIED_BUFFER = Class.forName("io.netty.buffer.Unpooled").getMethod("copiedBuffer", byteBufClass);
                BYTE_BUF_READABLE_BYTES = byteBufClass.getMethod("readableBytes");
                BYTE_BUF_READ_BYTES = byteBufClass.getDeclaredMethod("readBytes", byte[].class);
            }
        } catch (NoSuchMethodException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }
}
