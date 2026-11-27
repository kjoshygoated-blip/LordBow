package com.kartik.kodanda;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Sent when the player presses a switch key. delta: +1 next, -1 previous, +10 jump ahead. */
public record CycleAstraPayload(int delta) implements CustomPacketPayload {
    public static final Type<CycleAstraPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(KodandaMod.MODID, "cycle_astra"));
    public static final StreamCodec<ByteBuf, CycleAstraPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, CycleAstraPayload::delta, CycleAstraPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
