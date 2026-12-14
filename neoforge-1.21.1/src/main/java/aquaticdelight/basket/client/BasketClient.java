package aquaticdelight.basket.client;

import aquaticdelight.AquaticDelight;
import aquaticdelight.basket.Baskets;
import aquaticdelight.compat.curios.CuriosCompat;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class BasketClient {
    private static final KeyMapping OPEN = new KeyMapping("key.aquatic_delight.open_basket", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.aquatic_delight");

    @SubscribeEvent
    public static void models(ModelEvent.RegisterAdditional event) {
        event.register(BasketLidRenderer.MODEL);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Baskets.ENTITY.get(), context -> new BasketLidRenderer());
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
    }

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent event) {
        event.register(Baskets.MENU.get(), BasketScreen::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (CuriosCompat.isLoaded()) aquaticdelight.compat.curios.client.BasketRenderer.register();
        });
    }

    @EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            var game = Minecraft.getInstance();
            while (OPEN.consumeClick()) {
                if (game.screen == null && game.player != null && !Baskets.worn(game.player).isEmpty()) {
                    Baskets.requestOpen();
                }
            }
        }
    }
}
