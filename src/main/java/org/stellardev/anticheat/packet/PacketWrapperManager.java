package org.stellardev.anticheat.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Client;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInAbilities;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInClientCommand;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInCloseWindow;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInCustomPayload;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInHeldItemSlot;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInKeepAlive;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInLook;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInPosition;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInPositionLook;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInSteerVehicle;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInTransaction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAbilities;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAttachEntity;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityDestroy;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityEffect;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityTeleport;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityVelocity;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutExplosion;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutGameStateChange;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutLogin;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutNamedEntitySpawn;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutOpenWindow;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutPosition;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMove;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMoveLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRemoveEntityEffect;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutSetSlot;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutSpawnEntity;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutUpdateAttributes;
import org.stellardev.anticheat.util.PacketTypeUtil;

public class PacketWrapperManager {
    @SuppressWarnings("unchecked")
    private final Class<? extends PacketWrapper>[] clientWrappers = new Class[256];
    @SuppressWarnings("unchecked")
    private final Class<? extends PacketWrapper>[] serverWrappers = new Class[256];

    public PacketWrapperManager() {
        Client client = Client.getInstance();
        this.registerClient(Client.CLIENT_COMMAND, WrappedPacketInClientCommand.class);
        this.registerClient(Client.TRANSACTION, WrappedPacketInTransaction.class);
        this.registerClient(Client.WINDOW_CLICK, WrappedPacketInWindowClick.class);
        this.registerClient(Client.CLOSE_WINDOW, WrappedPacketInCloseWindow.class);
        this.registerClient(Client.CUSTOM_PAYLOAD, WrappedPacketInCustomPayload.class);
        this.registerClient(Client.USE_ENTITY, WrappedPacketInUseEntity.class);
        this.registerClient(Client.KEEP_ALIVE, WrappedPacketInKeepAlive.class);
        this.registerClient(Client.POSITION, WrappedPacketInPosition.class);
        this.registerClient(Client.POSITION_LOOK, WrappedPacketInPositionLook.class);
        this.registerClient(Client.LOOK, WrappedPacketInLook.class);
        this.registerClient(Client.FLYING, WrappedPacketInFlying.class);
        this.registerClient(Client.ABILITIES, WrappedPacketInAbilities.class);
        this.registerClient(Client.BLOCK_DIG, WrappedPacketInBlockDig.class);
        this.registerClient(Client.ENTITY_ACTION, WrappedPacketInEntityAction.class);
        this.registerClient(Client.STEER_VEHICLE, WrappedPacketInSteerVehicle.class);
        this.registerClient(Client.HELD_ITEM_SLOT, WrappedPacketInHeldItemSlot.class);
        this.registerClient(Client.ARM_ANIMATION, WrappedPacketInArmAnimation.class);
        this.registerClient(Client.BLOCK_PLACE, WrappedPacketInBlockPlace.class);
        Server server = Server.getInstance();
        this.registerServer(Server.SET_SLOT, WrappedPacketOutSetSlot.class);
        this.registerServer(Server.POSITION, WrappedPacketOutPosition.class);
        this.registerServer(Server.ENTITY_VELOCITY, WrappedPacketOutEntityVelocity.class);
        this.registerServer(Server.EXPLOSION, WrappedPacketOutExplosion.class);
        this.registerServer(Server.ABILITIES, WrappedPacketOutAbilities.class);
        this.registerServer(Server.ATTACH_ENTITY, WrappedPacketOutAttachEntity.class);
        this.registerServer(Server.ENTITY_EFFECT, WrappedPacketOutEntityEffect.class);
        this.registerServer(Server.REMOVE_ENTITY_EFFECT, WrappedPacketOutRemoveEntityEffect.class);
        this.registerServer(Server.UPDATE_ATTRIBUTES, WrappedPacketOutUpdateAttributes.class);
        this.registerServer(Server.ENTITY_LOOK, WrappedPacketOutEntityLook.class);
        if (!AntiCheat.getInstance().isLegacy17()) {
            this.registerServer(PacketTypeUtil.getRelEntityMoveLook(), WrappedPacketOutRelEntityMoveLook.class);
        }

        this.registerServer(Server.REL_ENTITY_MOVE, WrappedPacketOutRelEntityMove.class);
        this.registerServer(Server.ENTITY_TELEPORT, WrappedPacketOutEntityTeleport.class);
        this.registerServer(Server.NAMED_ENTITY_SPAWN, WrappedPacketOutNamedEntitySpawn.class);
        this.registerServer(Server.SPAWN_ENTITY, WrappedPacketOutSpawnEntity.class);
        this.registerServer(Server.ENTITY_DESTROY, WrappedPacketOutEntityDestroy.class);
        this.registerServer(Server.GAME_STATE_CHANGE, WrappedPacketOutGameStateChange.class);
        this.registerServer(Server.LOGIN, WrappedPacketOutLogin.class);
        this.registerServer(Server.OPEN_WINDOW, WrappedPacketOutOpenWindow.class);
    }

    public PacketWrapper wrap(boolean clientBound, PacketEvent event) {
        PacketType packetType = event.getPacketType();
        int packetId = packetType.getCurrentId();
        Class<? extends PacketWrapper> wrapperClass = clientBound ? this.clientWrappers[packetId] : this.serverWrappers[packetId];
        if (wrapperClass == null) {
            return null;
        }

        try {
            PacketWrapper wrapper = wrapperClass.newInstance();
            wrapper.read(event, event.getPacket());
            return wrapper;
        } catch (InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void registerClient(PacketType packetType, Class<? extends PacketWrapper> wrapperClass) {
        this.clientWrappers[packetType.getCurrentId()] = wrapperClass;
    }

    private void registerServer(PacketType packetType, Class<? extends PacketWrapper> wrapperClass) {
        this.serverWrappers[packetType.getCurrentId()] = wrapperClass;
    }
}
