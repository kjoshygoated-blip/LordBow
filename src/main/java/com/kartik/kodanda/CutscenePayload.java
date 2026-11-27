package com.kartik.kodanda;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> client. arrowId -1 = start the cutscene (show the shooter), otherwise = the arrow to follow. */
public record CutscenePayload(int arrowId) implements CustomPacketPayload {
    public static final Type<CutscenePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(KodandaMod.MODID, "cutscene"));
    public static final StreamCodec<ByteBuf, CutscenePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, CutscenePayload::arrowId, CutscenePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
