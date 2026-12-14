package aquaticdelight.smoke;

import aquaticdelight.basket.BasketMenu;
import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import vectorwing.farmersdelight.integration.jei.FDRecipeTypes;

@JeiPlugin
@EventBusSubscriber(modid = "aquatic_delight", value = Dist.CLIENT)
public final class JeiPortSmoke implements IModPlugin {
    private static IJeiRuntime runtime;
    private static int ticks;
    private static boolean checked;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("aquatic_delight:port_smoke");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jei) {
        runtime = jei;
    }

    private static <T> void check(RecipeType<T> type, int expected) {
        var manager = runtime.getRecipeManager();
        var category = manager.getRecipeCategory(type);
        var empty = runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup();
        int actual = 0;
        for (var entry : manager.createRecipeLookup(type).get().toList()) {
            if (entry instanceof RecipeHolder<?> recipe && recipe.id().getNamespace().equals("aquatic_delight")) {
                manager.createRecipeLayoutDrawable(category, entry, empty).orElseThrow();
                actual++;
            }
        }
        System.out.println("PORT JEI " + type.getUid() + " layouts=" + actual);
        if (actual != expected) throw new AssertionError(type + " expected " + expected);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var game = Minecraft.getInstance();
        if (!Boolean.getBoolean("aquaticdelight.join") || game.player == null || game.level == null
                || runtime == null || ++ticks < 110) return;
        if (!checked) {
            check(FDRecipeTypes.COOKING, 35);
            check(FDRecipeTypes.CUTTING, 54);
            check(RecipeTypes.CRAFTING, 40);
            check(RecipeTypes.SMELTING, 24);
            check(RecipeTypes.SMOKING, 25);
            check(RecipeTypes.CAMPFIRE_COOKING, 24);
            var visible = runtime.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK);
            for (var entry : ModItems.ITEMS.getEntries()) {
                if (visible.stream().noneMatch(stack -> stack.is(entry.get())))
                    throw new AssertionError(entry.getId());
            }
            checked = true;
            System.out.println("PORT JEI 127 items");
        }
        if (game.player.containerMenu instanceof BasketMenu menu && game.screen != null) {
            if (menu.size() != 43 || CuriosCompat.slotCount(game.player, "back") != 1)
                throw new AssertionError("basket sync " + menu.size());
            if (menu.collecting()) {
                if (ticks % 20 == 0) game.gameMode.handleInventoryButtonClick(menu.containerId, BasketMenu.TOGGLE);
                return;
            }
            System.out.println("PORT CLIENT PASS JEI Curios back=1 basketCells=" + menu.size() + " syncedToggle=off");
            game.player.closeContainer();
            game.stop();
        } else if (ticks % 30 == 0 && game.player.getMainHandItem().is(ModItems.FISH_BASKET.get())) {
            game.gameMode.useItem(game.player, InteractionHand.MAIN_HAND);
        }
    }
}
