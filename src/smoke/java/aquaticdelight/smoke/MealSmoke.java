package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static vectorwing.farmersdelight.common.registry.ModItems.ONION;
import static vectorwing.farmersdelight.common.registry.ModItems.TOMATO;

final class MealSmoke {
    static void run(ServerLevel level) {
        var meat = TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:raw_fish_meat"));
        var chopped = ModItems.CHOPPED_SCALLIONS.get();
        var grouper = aquaticexpansion.registry.ModItems.RAW_GROUPER.get();
        var ball = ModItems.FISH_BALL.get();
        var soup = ModItems.BOUILLABAISSE.get();
        var main = ModItems.STEAMED_GROUPER.get();
        var broth = ModItems.FISH_BALL_SOUP.get();
        var cooking = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get()).stream()
                .filter(r -> r.getId().getNamespace().equals("aquatic_delight")).toList();
        int original = aquaticdelight.recipe.SnowCrabCompat.available() ? 17 : 16;
        check(cooking.size() == original + (BluefinSmoke.hasSteak() ? 18 : 17), "pot recipe count");
        for (var recipe : cooking) {
            var output = recipe.getResultItem(level.registryAccess());
            if (FinaleSpec.isNew(output.getItem())) continue; // Checked by FinaleSmoke with per-dish yields.
            if (isBatch(output.getItem())) {
                float xp = output.is(ModItems.FISH_AND_CHIPS.get()) ? 1.0F : 0.8F;
                check(output.getCount() == 2 && recipe.getCookTime() == 200 && recipe.getExperience() == xp
                        && recipe.getOutputContainer().isEmpty(), "batch parameters " + recipe.getId());
                continue;
            }
            int time = output.is(ModItems.KOMBU_DASHI.get()) ? 100 : output.is(ModItems.SEAFOOD_PAELLA.get()) ? 300
                    : output.is(ModItems.ULTIMATE_UMAMI_FRIED_RICE.get()) ? 400 : 200;
            float xp = time == 100 ? 0.3F : time == 400 ? 2.0F : time == 300 ? 1.2F
                    : output.is(ModItems.STEAMED_SEA_BREAM.get()) ? 0.6F : output.is(broth) ? 0.7F
                    : output.is(ModItems.BRAISED_SEA_BREAM.get()) || output.is(ModItems.SCALLION_GROUPER.get())
                    || output.is(ModItems.CRAB_FRIED_RICE.get())
                    || output.is(ModItems.SEAFOOD_FRIED_RICE.get()) ? 0.8F : 1.0F;
            check(output.getCount() == 1 && recipe.getCookTime() == time
                    && recipe.getExperience() == xp
                    && recipe.getOutputContainer().is(Items.BOWL)
                    && recipe.getOutputContainer().getCount() == 1, "parameters " + recipe.getId());
            long sources = level.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.getResultItem(level.registryAccess()).is(output.getItem())).count();
            check(sources == 1, "alternative recipe " + output);
        }

        var noodles = ModItems.CRAB_ROE_NOODLES.get();
        var pasta = vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get();
        var crab = ModItems.CRAB_MEAT.get();
        var roe = ModItems.CRAB_ROE.get();
        var basket = new aquaticdelight.basket.BasketStorage(new ItemStack(ModItems.FISH_BASKET.get()), () -> {});
        check(basket.getContainerSize() > 0 && basket.space(new ItemStack(crab)) > 0
                && basket.insert(new ItemStack(noodles)) == 0 && basket.isEmpty(), "noodles excluded from basket");
        // FishSmoke separately verifies the exact membership of the fish tag.
        int accepted = 0;
        for (var candidate : ForgeRegistries.ITEMS.getValues()) {
            matches(level, cooking, candidate == pasta ? noodles : null, candidate, crab, roe);
            matches(level, cooking, candidate == crab ? noodles : null, roe, candidate, pasta);
            matches(level, cooking, candidate == roe ? noodles : null, crab, pasta, candidate);
            boolean fish = new ItemStack(candidate).is(meat);
            if (fish) accepted++;
            matches(level, cooking, fish ? soup : null, candidate, Items.COD, ONION.get(), Items.SALMON, TOMATO.get());
            if (fish) matches(level, cooking, soup, TOMATO.get(), candidate, candidate, ONION.get(), candidate);
            matches(level, cooking, candidate == grouper ? main
                    : candidate == aquaticexpansion.registry.ModItems.RAW_SEA_BREAM.get() ? ModItems.STEAMED_SEA_BREAM.get() : null,
                    chopped, candidate, chopped);
            matches(level, cooking, candidate == chopped ? main : null, grouper, chopped, candidate);
            matches(level, cooking, candidate == ball ? broth : null, candidate, ball, chopped, ball);
            matches(level, cooking, candidate == chopped ? broth : null, ball, ball, ball, candidate);
        }
        check(accepted == (BluefinSmoke.hasSteak() ? 32 : 31), "fish tag");
        matches(level, cooking, noodles, pasta, roe, crab);
        matches(level, cooking, noodles, crab, roe, pasta);
        matches(level, cooking, noodles, roe, pasta, crab);
        matches(level, cooking, null, pasta, crab, roe, Items.EGG);
        cook(level, noodles, roe, pasta, crab);
        eat(level, noodles, 12, Map.of(ModEffects.NOURISHMENT.get(), 6000, ModEffects.COMFORT.get(), 3600));
        LogUtils.getLogger().info("NOODLES PASS | exact inputs, 6 orders, hot pot, bowls, both effects, basket exclusion");
        cook(level, soup, ONION.get(), Items.COD, Items.COD, TOMATO.get(), Items.COD);
        cook(level, soup, ModItems.HAIRTAIL_CUT.get(), TOMATO.get(), grouper, ONION.get(), ModItems.SHARK_SLICE.get());
        cook(level, main, chopped, chopped, grouper);
        cook(level, broth, ball, chopped, ball, ball);
        eat(level, soup, 12, Map.of(ModEffects.NOURISHMENT.get(), 6000, ModEffects.COMFORT.get(), 3600));
        eat(level, main, 12, Map.of(ModEffects.NOURISHMENT.get(), 6000, ModEffects.COMFORT.get(), 7200));
        eat(level, broth, 10, Map.of(ModEffects.COMFORT.get(), 6000));
        for (var item : List.of(grouper, aquaticexpansion.registry.ModItems.COOKED_GROUPER.get(),
                ModItems.COOKED_FISH_BALL.get(), TOMATO.get(), ONION.get(), ModItems.MACKEREL_SLICE.get())) {
            var food = new ItemStack(item).getFoodProperties(null);
            LogUtils.getLogger().info("MEAL BASE {} hunger={} modifier={} effects={}", item, food.getNutrition(),
                    food.getSaturationModifier(), food.getEffects());
        }
        LogUtils.getLogger().info("MEAL PASS | {} items screened, 5 pot runs, bowls, effects and stacking",
                ForgeRegistries.ITEMS.getValues().size());
    }

    static void matches(ServerLevel level, List<CookingPotRecipe> recipes, Item expected, Item... inputs) {
        var grid = new RecipeWrapper(new ItemStackHandler(CookingPotRecipe.INPUT_SLOTS));
        for (int i = 0; i < inputs.length; i++) grid.setItem(i, new ItemStack(inputs[i]));
        int count = 0;
        for (var recipe : recipes) {
            if (!recipe.matches(grid, level)) continue;
            count++;
            check(expected != null && recipe.assemble(grid, level.registryAccess()).is(expected),
                    "unexpected match " + recipe.getId() + List.of(inputs));
        }
        check(count == (expected == null ? 0 : 1), "matches " + List.of(inputs));
    }

    private static boolean isBatch(Item item) {
        return item == ModItems.TAKOYAKI.get() || item == ModItems.OYSTER_OMELETTE.get() || item == ModItems.FISH_AND_CHIPS.get();
    }

    private static void cook(ServerLevel level, Item expected, Item... inputs) {
        cookFor(level, 200, expected, inputs);
    }

    static void cookFor(ServerLevel level, int duration, Item expected, Item... inputs) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 16);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()), "test area");
        level.setBlockAndUpdate(pos, ModBlocks.COOKING_POT.get().defaultBlockState());
        var pot = (CookingPotBlockEntity) level.getBlockEntity(pos);
        try {
            var inv = pot.getInventory();
            int container = CookingPotBlockEntity.CONTAINER_SLOT;
            int output = CookingPotBlockEntity.OUTPUT_SLOT;
            for (int i = 0; i < inputs.length; i++) inv.setStackInSlot(i, new ItemStack(inputs[i], 2));
            for (int i = 0; i < duration; i++) CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
            check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).isEmpty(), "no heat");
            level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
            for (int i = 0; i < duration - 1; i++) CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
            check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).isEmpty(), "early meal");
            CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
            if (isBatch(expected)) {
                check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).is(expected)
                        && inv.getStackInSlot(output).getCount() == 2, "first batch without bowl");
                for (int i = 0; i < inputs.length; i++) check(inv.getStackInSlot(i).getCount() == 1, "first batch input " + i);
                inv.setStackInSlot(container, new ItemStack(Items.BOWL));
                for (int i = 0; i < duration; i++) CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
                var batch = inv.extractItem(output, 64, false);
                check(batch.is(expected) && batch.getCount() == 4 && pot.getMeal().isEmpty(), "stacked batches");
                check(inv.extractItem(container, 64, false).is(Items.BOWL), "untouched bowl");
                for (int i = 0; i < inv.getSlots(); i++) check(inv.getStackInSlot(i).isEmpty(), "leftover " + i);
                return;
            }
            check(pot.getMeal().is(expected) && pot.getMeal().getCount() == 1
                    && inv.getStackInSlot(output).isEmpty(), "unserved " + expected);
            for (int i = 0; i < inputs.length; i++) check(inv.getStackInSlot(i).getCount() == 1, "input " + i);
            var bowls = new ItemStack(Items.BOWL, 2);
            check(pot.useHeldItemOnMeal(new ItemStack(Items.GLASS_BOTTLE)).isEmpty(), "invalid container");
            var served = pot.useHeldItemOnMeal(bowls);
            check(served.is(expected) && served.getCount() == 1 && pot.getMeal().isEmpty()
                    && pot.useHeldItemOnMeal(bowls).isEmpty() && bowls.getCount() == 1, "held bowl");
            inv.setStackInSlot(container, bowls);
            for (int i = 0; i < duration; i++) CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
            var second = inv.extractItem(output, 64, false);
            check(second.is(expected) && second.getCount() == 1, "stored bowl " + expected);
            for (int i = 0; i < inv.getSlots(); i++) check(inv.getStackInSlot(i).isEmpty(), "leftover " + i);
            LogUtils.getLogger().info("MEAL COOK {} -> {} x2, held and stored bowls", List.of(inputs), expected);
        } finally {
            pot.clearContent();
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    static void eat(ServerLevel level, Item item, int hunger, Map<MobEffect, Integer> effects) {
        eatStack(level, new ItemStack(item, 2), hunger, effects);
    }

    static void eatStack(ServerLevel level, ItemStack stack, int hunger, Map<MobEffect, Integer> effects) {
        check(stack.getCount() == 2, "two servings");
        var item = stack.getItem();
        float saturation = item == ModItems.KOMBU_DASHI.get() ? 0.5F : 0.8F;
        eatStack(level, stack, hunger, saturation, effects);
    }

    static void eatStack(ServerLevel level, ItemStack stack, int hunger, float saturation, Map<MobEffect, Integer> effects) {
        var item = stack.getItem();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.fromString("8969e680-72d3-4b13-b533-9fa37a74c064"), "MealQA"));
        var inventory = player.getInventory();
        inventory.clearContent();
        var food = stack.getFoodProperties(player);
        check(food != null && food.getNutrition() == hunger && food.getSaturationModifier() == saturation
                && !food.canAlwaysEat() && stack.getMaxStackSize() == 16 && stack.getUseDuration() == 32
                && stack.getRarity() == Rarity.COMMON && !ComposterBlock.COMPOSTABLES.containsKey(item)
                && food.getEffects().size() == effects.size()
                && food.getEffects().stream().allMatch(pair -> pair.getSecond() == 1.0F), "food " + item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        for (int left = 1; left >= 0; left--) {
            var data = player.getFoodData();
            data.setFoodLevel(20);
            check(!stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "full");
            data.setFoodLevel(20 - hunger);
            data.setSaturation(0);
            check(stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction()
                    && player.getActiveEffects().isEmpty(), "before eating");
            player.stopUsingItem();
            var result = stack.finishUsingItem(level, player);
            player.setItemInHand(InteractionHand.MAIN_HAND, result);
            check(result.is(left == 1 ? item : Items.BOWL) && result.getCount() == 1
                    && inventory.countItem(Items.BOWL) == 2 - left && inventory.countItem(item) == left, "bowl count");
            check(data.getFoodLevel() == 20 && Math.abs(data.getSaturationLevel() - Math.min(20, 2 * saturation * hunger)) < 0.0001F,
                    "nutrition " + item);
            check(player.getActiveEffects().size() == effects.size(), "effects " + item);
            effects.forEach((type, ticks) -> {
                var effect = player.getEffect(type);
                check(effect != null && effect.getAmplifier() == (type == net.minecraft.world.effect.MobEffects.REGENERATION ? 1 : 0) && effect.getDuration() == ticks, "effect " + type);
            });
            player.removeAllEffects();
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Meal test failed: " + message);
    }
}
