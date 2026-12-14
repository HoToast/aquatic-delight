package aquaticdelight.basket.client;

import aquaticdelight.AquaticDelight;
import aquaticdelight.basket.Baskets;
import aquaticdelight.compat.curios.CuriosCompat;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(Baskets.MENU.get(), BasketScreen::new);
            if (CuriosCompat.isLoaded()) aquaticdelight.compat.curios.client.BasketRenderer.register();
        });
    }

    @Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            var game = Minecraft.getInstance();
            while (OPEN.consumeClick()) {
                if (game.screen == null && game.player != null && !Baskets.worn(game.player).isEmpty()) {
                    Baskets.requestOpen();
                }
            }
        }
    }
}
