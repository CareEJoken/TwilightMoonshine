package twilightmoonshine.data;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RecipeLearnedPayload(Identifier recipe) implements CustomPacketPayload {
    public static final Type<RecipeLearnedPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath("twilightmoonshine", "recipe_learned"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeLearnedPayload> STREAM_CODEC =
        StreamCodec.composite(Identifier.STREAM_CODEC, RecipeLearnedPayload::recipe, RecipeLearnedPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
