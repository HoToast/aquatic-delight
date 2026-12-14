package aquaticdelight.recipe;

import aquaticdelight.AquaticDelight;
import aquaticdelight.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.event.AddReloadListenerEvent;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;

/** FD rolls each unit independently with Fortune. Roll selected byproducts once per cut at their declared chance. */
public final class FixedChanceResult extends ChanceResult {
    private FixedChanceResult(ChanceResult result) {
        super(result.getStack(), result.getChance());
    }

    @Override
    public ItemStack rollOutput(RandomSource random, int fortune) {
        return random.nextFloat() < getChance() ? getStack().copy() : ItemStack.EMPTY;
    }

    public static void onReload(AddReloadListenerEvent event) {
        var recipes = event.getServerResources().getRecipeManager();
        // Runs after the recipe manager has applied the datapacks. Preserve FD's native serializer and JEI data.
        event.addListener((ResourceManagerReloadListener) resources -> {
            fixChance(recipes, "raw_swimming_crab", ModItems.CRAB_ROE.get());
            fixChance(recipes, "raw_brown_crab", ModItems.CRAB_ROE.get());
            fixChance(recipes, "raw_cuttlefish", aquaticexpansion.registry.ModItems.CUTTLEBONE.get());
        });
    }

    private static void fixChance(RecipeManager recipes, String input, Item byproduct) {
        var id = ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, "cutting/" + input);
        if (recipes.byKey(id).orElse(null) instanceof CuttingBoardRecipe recipe) {
            recipe.getRollableResults().replaceAll(result -> result.getStack().is(byproduct)
                    ? new FixedChanceResult(result) : result);
        }
    }
}
