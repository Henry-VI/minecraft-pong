package ca.henryvaniersel.larpilano_secondary.client;

import ca.henryvaniersel.larpilano_secondary.LarpilanoSecondary;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class LarpilanoSecondaryClient implements ClientModInitializer {
	public static int playerY   = 0;
	public static int[] ballPos = new int[]{0,0};
	public static int[] ballDir = new int[]{1,0};
	public static boolean backgroundIsHidden = true;
	public static boolean lostPong = false;


	@Override
	public void onInitializeClient() {
		PayloadTypeRegistry.serverboundPlay().register(ServerboundPongLossPayload.TYPE, ServerboundPongLossPayload.CODEC);
		KeyMapping.Category CATEGORY = KeyMapping.Category.register(
				LarpilanoSecondary.id("pong")
		);
		KeyMapping up = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"up",
						InputConstants.KEY_UP,
						CATEGORY
				)
		);

		KeyMapping down = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"down",
						InputConstants.KEY_DOWN,
						CATEGORY
				)
		);

		KeyMapping hideBG = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"hide background",
						InputConstants.KEY_X,
						CATEGORY
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			//graphics.guiHeight()/2-paddleHeight/2
            int guiHeight = client.getWindow().getHeight();
			int paddleHeight = guiHeight/5;
			int magicCapNumber = guiHeight/2-paddleHeight/2;
			if (up.isDown() && playerY+magicCapNumber>0) {
				playerY-=guiHeight/50;
			}
			if (down.isDown() && playerY-magicCapNumber<0) {
				playerY+=guiHeight/50;
			}

			while (hideBG.consumeClick())
				backgroundIsHidden = !backgroundIsHidden;
		});


		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LarpilanoSecondary.id("before_chat"), LarpilanoSecondaryClient::extract);
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		// blackout background so I don't get stabbed
		if (LarpilanoSecondaryClient.backgroundIsHidden)
			graphics.fill(0,0, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
		if (Minecraft.getInstance().gui.isPausing())
			return;
		int ballSize = graphics.guiWidth()/50;
		LarpilanoSecondaryClient.ballPos[0] += graphics.guiHeight()/100 * ballDir[0];
		LarpilanoSecondaryClient.ballPos[1] -= graphics.guiHeight()/100 * ballDir[1];
		//LarpilanoSecondaryClient.ballPos = new int[]{0,0};
		//ballDir[0] = 1;
		int[] ballPosition = new int[]{
				graphics.guiWidth()/2-ballSize/4+LarpilanoSecondaryClient.ballPos[0],
				graphics.guiHeight()/2-ballSize/4+LarpilanoSecondaryClient.ballPos[1]
		};
		int paddleHeight = graphics.guiHeight()/5;
		int paddleWidth  = graphics.guiWidth()/32;
		int playerY      = graphics.guiHeight()/2-paddleHeight/2+LarpilanoSecondaryClient.playerY;
		int botY         = Math.clamp(graphics.guiHeight()/2-paddleHeight/2+ballPos[1], 0, graphics.guiHeight()-paddleHeight);
		if (ballPosition[0] > graphics.guiWidth()-paddleWidth) {
			ballDir[0] = -1;
			if (ballDir[1] == 0)
				ballDir[1] = -1;
		} else if (ballPosition[0] < paddleWidth) {
			if (ballPosition[1] > playerY && ballPosition[1] < playerY+paddleHeight) {
				ballDir[0] = 1;
				if (ballDir[1] == 0)
					ballDir[1] = -1;
			} else {
				ballPos = new int[]{0,0};
				lostPong = true;
                assert Minecraft.getInstance().player != null;
				ClientPlayNetworking.send(new ServerboundPongLossPayload(Minecraft.getInstance().player.getStringUUID()));
			}
		} else if (ballPosition[1] > graphics.guiHeight()-ballSize) {
			ballDir[1] *= -1;
			ballPosition[0]--;
		} else if (ballPosition[1] < ballSize) {
			ballDir[1] *= -1;
			ballPosition[1]++;
		}
		//System.out.println(Arrays.toString(ballDir));

		// player code
		graphics.fill(0, playerY, paddleWidth, playerY+paddleHeight, 0xFFFFFFFF);

		// bot code
		graphics.fill(graphics.guiWidth()-paddleWidth, botY, graphics.guiWidth(), botY+paddleHeight, 0xFFFFFFFF);

		// ball code
		graphics.fill(ballPosition[0]-ballSize/2, ballPosition[1]-ballSize/2, ballPosition[0]+ballSize/2, ballPosition[1]+ballSize/2, 0xFFFFFFFF);

        assert Minecraft.getInstance().gui.screen() != null;
        graphics.text(Minecraft.getInstance().font, "hi liam robert marshal ily", graphics.guiWidth()/2, 20, 0xFFFFFFFF);
	}

	public record ServerboundPongLossPayload(String playerUuid) implements CustomPacketPayload {
		public static final Identifier PONG_LOSS_PAYLOAD_ID = LarpilanoSecondary.id("pong_loss");
		public static final CustomPacketPayload.Type<ServerboundPongLossPayload> TYPE = new CustomPacketPayload.Type<>(PONG_LOSS_PAYLOAD_ID);
		public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundPongLossPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ServerboundPongLossPayload::playerUuid, ServerboundPongLossPayload::new);

		@Override
		public @NonNull Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}