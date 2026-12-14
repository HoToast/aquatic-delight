package aquaticdelight.smoke;

import aquaticdelight.recipe.SnowCrabCompat;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.Map;

import static aquaticdelight.registry.ModItems.*;
import static aquaticexpansion.registry.ModItems.RAW_BROWN_CRAB;
import static aquaticexpansion.registry.ModItems.RAW_KING_CRAB_LEG;
import static aquaticexpansion.registry.ModItems.RAW_OYSTER;
import static aquaticexpansion.registry.ModItems.RAW_SEA_URCHIN;
import static aquaticexpansion.registry.ModItems.RAW_SWIMMING_CRAB;
import static vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.TOMATO;

final class CrabSmoke {
    static void run(ServerLevel level) {
        var meat = CRAB_MEAT.get();
        var cooked = COOKED_CRAB_MEAT.get();
        SkewerSmoke.eat(level, meat, 2, 0.3F);
        SkewerSmoke.eat(level, cooked, 4, 0.8F);
        SkewerSmoke.eat(level, CRAB_ROE.get(), 2, 0.6F);
        SkewerSmoke.eat(level, SEA_URCHIN_ROE.get(), 2, 0.6F);
        SkewerSmoke.cook(level, meat, cooked, RecipeType.SMELTING, 100, 0.2F);
        SkewerSmoke.cook(level, meat, cooked, RecipeType.SMOKING, 50, 0.2F);
        SkewerSmoke.cook(level, meat, cooked, RecipeType.CAMPFIRE_COOKING, 300, 0);
        cut(level, RAW_SWIMMING_CRAB.get(), 2, 1);
        cut(level, RAW_BROWN_CRAB.get(), 3, 2);
        cut(level, RAW_SEA_URCHIN.get(), 2, 0);
        cut(level, aquaticexpansion.registry.ModItems.RAW_CUTTLEFISH.get(), 2, 1);

        var rice = RICE.get();
        var scallion = CHOPPED_SCALLIONS.get();
        var leg = RAW_KING_CRAB_LEG.get();
        var crab = CRAB_FRIED_RICE.get();
        var seafood = SEAFOOD_FRIED_RICE.get();
        var paella = SEAFOOD_PAELLA.get();
        var umami = ULTIMATE_UMAMI_FRIED_RICE.get();
        boolean snow = SnowCrabCompat.available();
        var pots = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get());
        var fish = TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:raw_fish_meat"));
        var slices = TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:raw_fish_slices"));
        var crabs = TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:raw_crab_meat"));
        int crabCount = 0, fishCount = 0, sliceCount = 0;
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            var stack = new ItemStack(item);
            boolean isCrab = item == meat || snow && item == leg;
            check(stack.is(crabs) == isCrab && !(isCrab && stack.is(fish)), "crab tag " + item);
            if (isCrab) crabCount++;
            if (stack.is(fish)) fishCount++;
            if (stack.is(slices)) sliceCount++;
            MealSmoke.matches(level, pots, isCrab ? crab : stack.is(fish) ? seafood : null, rice, item, Items.EGG, scallion);
            MealSmoke.matches(level, pots, stack.is(slices) ? paella : null, TOMATO.get(), rice, item, RAW_OYSTER.get(), meat);
        }
        check(crabCount == (snow ? 2 : 1) && fishCount == (BluefinSmoke.hasSteak() ? 32 : 31) && sliceCount == 12, "tag sizes");
        for (var main : List.of(meat, Items.COD)) {
            MealSmoke.matches(level, pots, null, COOKED_RICE.get(), main, Items.EGG, scallion);
            MealSmoke.matches(level, pots, null, rice, main, Items.EGG);
            MealSmoke.matches(level, pots, null, rice, main, scallion);
            MealSmoke.matches(level, pots, null, rice, main, Items.EGG, SCALLION.get());
        }
        var slice = MACKEREL_SLICE.get();
        MealSmoke.matches(level, pots, null, rice, rice, slice, meat, RAW_OYSTER.get(), TOMATO.get());
        MealSmoke.matches(level, pots, null, rice, slice, leg, RAW_OYSTER.get(), TOMATO.get());
        MealSmoke.matches(level, pots, null, rice, slice, meat, aquaticexpansion.registry.ModItems.RAW_CUTTLEFISH.get(), TOMATO.get());
        MealSmoke.matches(level, pots, null, COOKED_RICE.get(), slice, meat, RAW_OYSTER.get(), TOMATO.get());
        Item[] fixed = {rice, CRAB_ROE.get(), leg, SEA_URCHIN_ROE.get(), BONITO_FLAKES.get(), scallion};
        Item[] bad = {COOKED_RICE.get(), meat, meat, RAW_SEA_URCHIN.get(), DRIED_BONITO.get(), SCALLION.get()};
        MealSmoke.matches(level, pots, snow ? umami : null, fixed);
        for (int i = 0; i < fixed.length; i++) {
            var wrong = fixed.clone();
            wrong[i] = bad[i];
            MealSmoke.matches(level, pots, null, wrong);
            wrong[i] = Items.AIR;
            MealSmoke.matches(level, pots, null, wrong);
        }
        MealSmoke.cookFor(level, 200, crab, scallion, meat, rice, Items.EGG);
        if (snow) MealSmoke.cookFor(level, 200, crab, Items.EGG, scallion, leg, rice);
        MealSmoke.cookFor(level, 200, seafood, Items.EGG, scallion, rice, BARRACUDA_CUT.get());
        MealSmoke.cookFor(level, 300, paella, slice, meat, TOMATO.get(), RAW_OYSTER.get(), rice);
        if (snow) MealSmoke.cookFor(level, 400, umami, fixed);
        var nourishment = ModEffects.NOURISHMENT.get();
        MealSmoke.eat(level, crab, 12, Map.of(nourishment, 6000));
        MealSmoke.eat(level, seafood, 12, Map.of(nourishment, 6000));
        MealSmoke.eat(level, paella, 16, Map.of(nourishment, 9600));
        MealSmoke.eat(level, umami, 14, Map.of(nourishment, 12000, ModEffects.COMFORT.get(), 12000,
                MobEffects.REGENERATION, 300, MobEffects.DAMAGE_RESISTANCE, 3600, MobEffects.LUCK, 6000));
        LogUtils.getLogger().info("RICE PASS | {} items screened, crab={} fish={} slices={}, no overlap, raw rice, pots, bowls, 5 effects",
                ForgeRegistries.ITEMS.getValues().size(), crabCount, fishCount, sliceCount);
    }

    private static void cut(ServerLevel level, Item input, int count, int bonusCount) {
        boolean squid = input == aquaticexpansion.registry.ModItems.RAW_CUTTLEFISH.get();
        Item primaryItem = squid ? CUTTLEFISH_TENTACLES.get() : bonusCount == 0 ? SEA_URCHIN_ROE.get() : CRAB_MEAT.get();
        Item extra = squid ? aquaticexpansion.registry.ModItems.CUTTLEBONE.get() : CRAB_ROE.get();
        float chance = squid ? 0.25F : 0.5F;
        var id = ResourceLocation.parse("aquatic_delight:cutting/" + ForgeRegistries.ITEMS.getKey(input).getPath());
        var recipe = (CuttingBoardRecipe) level.getRecipeManager().byKey(id).orElseThrow();
        var results = recipe.getRollableResults();
        check(results.get(0).getChance() == 1 && !recipe.getTool().test(new ItemStack(MEAT_MALLET.get())), "tool");
        if (bonusCount > 0) {
            var bonus = results.get(1);
            check(bonus.getChance() == chance && bonus.getStack().getCount() == bonusCount && bonus.getStack().is(extra), "chance");
            for (int fortune : List.of(0, 3)) {
                var rng = RandomSource.create(12485);
                int hits = 0;
                for (int n = 0; n < 10000; n++) {
                    int amount = bonus.rollOutput(rng, fortune).getCount();
                    check(amount == 0 || amount == bonusCount, "partial bonus");
                    if (amount > 0) hits++;
                }
                check(Math.abs(hits - 10000 * chance) < 300, "distribution");
                LogUtils.getLogger().info("BONUS {} fortune {}: {}/10000 bundles of {}", input, fortune, hits, bonusCount);
            }
        }
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var area = new AABB(pos).inflate(2);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()) && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "area");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            var tool = new ItemStack(SEA_PLATINUM_KNIFE.get());
            int hits = 0;
            for (int n = 1; n <= 256; n++) {
                if (n == 129) tool.enchant(Enchantments.BLOCK_FORTUNE, 3);
                board.addItem(new ItemStack(input));
                if (n == 1) check(!board.processStoredItemUsingTool(new ItemStack(MEAT_MALLET.get()), null)
                        && board.getStoredItem().is(input), "mallet");
                check(board.processStoredItemUsingTool(tool, null) && board.isEmpty() && tool.getDamageValue() == n, "wear");
                int primary = 0, bonus = 0;
                for (var entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
                    var stack = entity.getItem();
                    if (stack.is(primaryItem)) primary += stack.getCount();
                    else if (stack.is(extra)) bonus += stack.getCount();
                    else throw new IllegalStateException("Unexpected drop " + stack);
                    entity.discard();
                }
                check(primary == count && (bonus == 0 || bonus == bonusCount), "drop count");
                if (bonus > 0) hits++;
            }
            check(bonusCount == 0 ? hits == 0 : hits > 0 && hits < 256, "board rolls");
            LogUtils.getLogger().info("BOARD PASS | {} x256, fixed {}, bonus hits {} x{}", input, count, hits, bonusCount);
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Crab test: " + message);
    }
}
