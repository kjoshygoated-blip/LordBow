package com.kartik.kodanda;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: does this player want the shooting cutscene? */
public record CutsceneSettingPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<CutsceneSettingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(KodandaMod.MODID, "cutscene_setting"));
    public static final StreamCodec<ByteBuf, CutsceneSettingPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, CutsceneSettingPayload::enabled, CutsceneSettingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
