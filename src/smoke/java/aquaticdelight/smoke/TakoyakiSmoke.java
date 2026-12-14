package aquaticdelight.smoke;

import aquaticexpansion.registry.ModPotions;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;

import static aquaticdelight.registry.ModItems.*;
import static aquaticexpansion.registry.ModItems.CUTTLEBONE;
import static aquaticexpansion.registry.ModItems.RAW_CUTTLEFISH;
import static vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH;

final class TakoyakiSmoke {
    static void run(ServerLevel level) {
        var raw = RAW_FISH_BALL_SKEWER.get();
        var grilled = GRILLED_FISH_BALL_SKEWER.get();
        var tentacles = CUTTLEFISH_TENTACLES.get();
        var cooked = COOKED_CUTTLEFISH_TENTACLES.get();
        var meal = TAKOYAKI.get();
        SkewerSmoke.eat(level, raw, 4, 0.3F);
        SkewerSmoke.eat(level, grilled, 10, 0.8F);
        SkewerSmoke.eat(level, tentacles, 2, 0.3F);
        SkewerSmoke.eat(level, cooked, 4, 0.6F);
        SkewerSmoke.eat(level, meal, 7, 0.8F);
        for (var item : List.of(raw, grilled, tentacles, cooked, meal)) {
            long sources = level.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.getResultItem(level.registryAccess()).is(item)).count();
            check(sources == (item == grilled || item == cooked ? 3 : 1), "sources " + item);
        }
        craft(level);
        SkewerSmoke.cook(level, raw, grilled, RecipeType.SMELTING, 200, 0.35F);
        SkewerSmoke.cook(level, raw, grilled, RecipeType.SMOKING, 100, 0.35F);
        SkewerSmoke.cook(level, raw, grilled, RecipeType.CAMPFIRE_COOKING, 600, 0);
        SkewerSmoke.cook(level, tentacles, cooked, RecipeType.SMELTING, 100, 0.2F);
        SkewerSmoke.cook(level, tentacles, cooked, RecipeType.SMOKING, 50, 0.2F);
        SkewerSmoke.cook(level, tentacles, cooked, RecipeType.CAMPFIRE_COOKING, 300, 0);

        var recipes = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get()).stream()
                .filter(r -> r.getId().getNamespace().equals("aquatic_delight")).toList();
        var dough = WHEAT_DOUGH.get();
        var onion = CHOPPED_SCALLIONS.get();
        var flakes = BONITO_FLAKES.get();
        Item[] ingredients = {flakes, dough, onion, Items.EGG, tentacles};
        MealSmoke.matches(level, recipes, meal, ingredients);
        MealSmoke.matches(level, recipes, meal, tentacles, onion, flakes, dough, Items.EGG);
        for (int i = 0; i < ingredients.length; i++) {
            var missing = ingredients.clone();
            missing[i] = Items.AIR;
            MealSmoke.matches(level, recipes, null, missing);
        }
        for (var bad : List.of(cooked, RAW_CUTTLEFISH.get(), Items.INK_SAC))
            MealSmoke.matches(level, recipes, null, flakes, dough, onion, Items.EGG, bad);
        MealSmoke.matches(level, recipes, null, DRIED_BONITO.get(), dough, onion, Items.EGG, tentacles);
        MealSmoke.matches(level, recipes, null, flakes, dough, SCALLION.get(), Items.EGG, tentacles);
        MealSmoke.matches(level, recipes, null, flakes, dough, onion, Items.EGG, tentacles, tentacles);
        MealSmoke.cookFor(level, 200, meal, ingredients);
        var base = brew(PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD),
                CUTTLEBONE.get(), ModPotions.RESISTANCE.get(), 1800, 0);
        brew(base.copy(), Items.REDSTONE, ModPotions.LONG_RESISTANCE.get(), 4800, 0);
        brew(base.copy(), Items.GLOWSTONE_DUST, ModPotions.STRONG_RESISTANCE.get(), 900, 1);
        LogUtils.getLogger().info("TAKO PASS | 5 foods, both grids, 6 heat recipes, pot x2 twice without bowls consumed, 3 brews");
    }

    private static ItemStack brew(ItemStack input, Item ingredient, Potion expected, int ticks, int amplifier) {
        var result = BrewingRecipeRegistry.getOutput(input, new ItemStack(ingredient));
        check(PotionUtils.getPotion(result) == expected && PotionUtils.getMobEffects(result).size() == 1, "brew " + ingredient);
        var effect = PotionUtils.getMobEffects(result).get(0);
        check(effect.getEffect() == MobEffects.DAMAGE_RESISTANCE && effect.getDuration() == ticks
                && effect.getAmplifier() == amplifier, "resistance");
        return result;
    }

    private static void craft(ServerLevel level) {
        var player = FakePlayerFactory.getMinecraft(level);
        for (int n : List.of(2, 3)) {
            var grid = new TransientCraftingContainer(player.inventoryMenu, n, n);
            int last = n * n - 1;
            grid.setItem(1, new ItemStack(FISH_BALL.get()));
            grid.setItem(n, new ItemStack(FISH_BALL.get()));
            grid.setItem(last, new ItemStack(FISH_BALL.get()));
            grid.setItem(0, new ItemStack(Items.BAMBOO));
            check(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).isEmpty(), "bamboo");
            grid.setItem(0, new ItemStack(Items.STICK));
            for (var bad : List.of(Items.AIR, COOKED_FISH_BALL.get(), CHOPPED_SCALLIONS.get())) {
                grid.setItem(last, new ItemStack(bad));
                check(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).isEmpty(), "invalid " + bad);
            }
            grid.setItem(last, new ItemStack(FISH_BALL.get()));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
            var result = recipe.assemble(grid, level.registryAccess());
            check(result.is(RAW_FISH_BALL_SKEWER.get()) && result.getCount() == 1, "craft");
            new ResultSlot(player, grid, new ResultContainer(), 0, 0, 0).onTake(player, result);
            check(grid.isEmpty(), "consumption");
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Takoyaki test: " + message);
    }
}
