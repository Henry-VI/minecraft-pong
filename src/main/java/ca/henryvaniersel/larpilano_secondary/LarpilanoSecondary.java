package ca.henryvaniersel.larpilano_secondary;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

public class LarpilanoSecondary implements ModInitializer {
	public static final String MOD_ID = "larpilano_secondary";

	@Override
	public void onInitialize() {
		/*if (ca.henryvaniersel.larpilano_secondary.client.LarpilanoSecondaryClient.isDead) {

		}*/
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
