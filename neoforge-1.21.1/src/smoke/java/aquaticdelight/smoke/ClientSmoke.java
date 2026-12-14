package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import aquaticdelight.basket.client.BasketLidRenderer;
import aquaticdelight.compat.curios.CuriosCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "aquatic_delight", value = Dist.CLIENT)
public final class ClientSmoke {
    private static int ticks;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var game = Minecraft.getInstance();
        if (Boolean.getBoolean("aquaticdelight.join") || System.getProperty("aquaticdelight.curios") == null || game.getOverlay() != null
                || !(game.screen instanceof TitleScreen) || ++ticks != 80) return;
        var missing = game.getModelManager().getMissingModel();
        int count = 0;
        for (var entry : ModItems.ITEMS.getEntries()) {
            var stack = new ItemStack(entry.get());
            if (game.getItemRenderer().getModel(stack, null, null, 0) == missing
                    || !I18n.exists(stack.getDescriptionId())) {
                throw new AssertionError("Missing item " + entry.getId() + " " + stack.getDescriptionId());
            }
            count++;
        }
        if (count != 127 || game.getModelManager().getModel(BasketLidRenderer.MODEL) == missing
                || CuriosCompat.isLoaded() != Boolean.getBoolean("aquaticdelight.curios"))
            throw new AssertionError("client assets or environment");
        System.out.println("PORT CLIENT PASS items=" + count + " lid=true curios=" + CuriosCompat.isLoaded()
                + " jei=" + ModList.get().isLoaded("jei"));
        game.stop();
    }
}
