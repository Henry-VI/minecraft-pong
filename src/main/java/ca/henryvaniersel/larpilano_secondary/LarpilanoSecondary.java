package ca.henryvaniersel.larpilano_secondary;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class LarpilanoSecondary implements ModInitializer {
	public static final String MOD_ID = "larpilano_secondary";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(ServerboundPongLossPayload.TYPE, ServerboundPongLossPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ServerboundPongLossPayload.TYPE, (_, context) -> {
			ServerPlayer player = context.player();
			player.kill(player.level());
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
