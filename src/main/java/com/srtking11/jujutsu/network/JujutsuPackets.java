package com.srtking11.jujutsu.network;

import com.srtking11.jujutsu.JujutsuMod;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.UUID;

public final class JujutsuPackets {
    public record ToggleFormPayload() implements CustomPayload {
        public static final Id<ToggleFormPayload> ID = new Id<>(Identifier.of(JujutsuMod.MOD_ID, "toggle_form"));
        public static final PacketCodec<PacketByteBuf, ToggleFormPayload> CODEC = PacketCodec.unit(new ToggleFormPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record DomainPayload() implements CustomPayload {
        public static final Id<DomainPayload> ID = new Id<>(Identifier.of(JujutsuMod.MOD_ID, "domain"));
        public static final PacketCodec<PacketByteBuf, DomainPayload> CODEC = PacketCodec.unit(new DomainPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record SyncStatePayload(UUID playerId, int fingers, boolean sukunaForm, boolean gojoDomainActive) implements CustomPayload {
        public static final Id<SyncStatePayload> ID = new Id<>(Identifier.of(JujutsuMod.MOD_ID, "sync_state"));
        public static final PacketCodec<PacketByteBuf, SyncStatePayload> CODEC = PacketCodec.of(
                (value, buf) -> {
                    buf.writeUuid(value.playerId);
                    buf.writeVarInt(value.fingers);
                    buf.writeBoolean(value.sukunaForm);
                    buf.writeBoolean(value.gojoDomainActive);
                },
                buf -> new SyncStatePayload(
                        buf.readUuid(),
                        buf.readVarInt(),
                        buf.readBoolean(),
                        buf.readBoolean()
                )
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private JujutsuPackets() {}

    public static void registerPayloadTypes() {
        PayloadTypeRegistry.playC2S().register(ToggleFormPayload.ID, ToggleFormPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DomainPayload.ID, DomainPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncStatePayload.ID, SyncStatePayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(ToggleFormPayload.ID, (payload, context) ->
                context.server().execute(() -> JujutsuMod.handleToggleForm(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(DomainPayload.ID, (payload, context) ->
                context.server().execute(() -> JujutsuMod.handleDomain(context.player())));
    }

    public static void syncState(ServerPlayerEntity player, PlayerJujutsuState.Data state) {
        SyncStatePayload payload = new SyncStatePayload(player.getUuid(), state.fingers, state.sukunaForm, state.gojoDomainActive);
        for (ServerPlayerEntity viewer : player.getServerWorld().getPlayers()) {
            ServerPlayNetworking.send(viewer, payload);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(SyncStatePayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    var state = PlayerJujutsuState.get(payload.playerId());
                    state.fingers = payload.fingers();
                    state.sukunaForm = payload.sukunaForm();
                    state.gojoDomainActive = payload.gojoDomainActive();
                }));
    }

    @Environment(EnvType.CLIENT)
    public static void sendToggleForm() {
        ClientPlayNetworking.send(new ToggleFormPayload());
    }

    @Environment(EnvType.CLIENT)
    public static void sendDomain() {
        ClientPlayNetworking.send(new DomainPayload());
    }
}
