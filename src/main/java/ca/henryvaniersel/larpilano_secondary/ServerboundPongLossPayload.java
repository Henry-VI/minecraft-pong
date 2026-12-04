package ca.henryvaniersel.larpilano_secondary;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record ServerboundPongLossPayload(String playerUuid) implements CustomPacketPayload {
    public static final Identifier PONG_LOSS_PAYLOAD_ID = LarpilanoSecondary.id("pong_loss");
    public static final CustomPacketPayload.Type<ServerboundPongLossPayload> TYPE = new CustomPacketPayload.Type<>(PONG_LOSS_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundPongLossPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ServerboundPongLossPayload::playerUuid, ServerboundPongLossPayload::new);

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}