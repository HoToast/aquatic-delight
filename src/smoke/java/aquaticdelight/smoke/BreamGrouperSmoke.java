package aquaticdelight.smoke;

import aquaticdelight.basket.BasketStorage;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.Map;

import static aquaticdelight.registry.ModItems.*;
import static aquaticexpansion.registry.ModItems.RAW_GROUPER;
import static aquaticexpansion.registry.ModItems.RAW_SEA_BREAM;
import static vectorwing.farmersdelight.common.registry.ModItems.ONION;
import static vectorwing.farmersdelight.common.registry.ModItems.RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.TOMATO;

final class BreamGrouperSmoke {
    static void run(ServerLevel level) {
        var recipes = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get());
        var basket = new BasketStorage(new ItemStack(FISH_BASKET.get()), () -> {});
        check(basket.getContainerSize() > 0, "basket");
        check(ITEMS.getEntries().stream().noneMatch(i -> i.getId().getPath().contains("uwajima")), "reserved item");
        check(recipes.stream().noneMatch(r -> r.getId().getPath().contains("uwajima")), "reserved recipe");
        var bream = RAW_SEA_BREAM.get();
        var grouper = RAW_GROUPER.get();
        var chopped = CHOPPED_SCALLIONS.get();
        var slice = GROUPER_SLICE.get();
        var meals = Map.of(
                TAI_MESHI.get(), new Item[]{KOMBU_DASHI.get(), bream, RICE.get()},
                BRAISED_SEA_BREAM.get(), new Item[]{ONION.get(), chopped, Items.SUGAR, bream},
                STEAMED_SEA_BREAM.get(), new Item[]{chopped, bream, chopped},
                SWEET_AND_SOUR_GROUPER.get(), new Item[]{TOMATO.get(), Items.SUGAR, grouper, Items.SUGAR},
                SCALLION_GROUPER.get(), new Item[]{SCALLION.get(), slice, ONION.get(), slice},
                STEAMED_GROUPER.get(), new Item[]{chopped, grouper, chopped});
        for (var entry : meals.entrySet()) {
            var meal = entry.getKey();
            var inputs = entry.getValue();
            check(basket.space(new ItemStack(meal)) == 0 && basket.insert(new ItemStack(meal)) == 0, "basket " + meal);
            MealSmoke.matches(level, recipes, meal, inputs);
            // Two steamed fish share the same garnish. Restrict the substitution sweep to the recipe under test.
            var specific = recipes.stream().filter(r -> r.getResultItem(level.registryAccess()).is(meal)).toList();
            check(specific.size() == 1, "source " + meal);
            for (int i = 0; i < inputs.length; i++) {
                var variant = inputs.clone();
                for (Item candidate : ForgeRegistries.ITEMS.getValues()) {
                    variant[i] = candidate;
                    MealSmoke.matches(level, specific, candidate == inputs[i] ? meal : null, variant);
                }
            }
            if (meal != TAI_MESHI.get() && meal != STEAMED_GROUPER.get()) MealSmoke.cookFor(level, 200, meal, inputs);
        }
        MealSmoke.matches(level, recipes, null, bream, RICE.get(), Items.DRIED_KELP, BONITO_FLAKES.get());
        MealSmoke.matches(level, recipes, null, bream, RICE.get(), Items.KELP, BONITO_FLAKES.get());
        var nourishment = ModEffects.NOURISHMENT.get();
        var comfort = ModEffects.COMFORT.get();
        MealSmoke.eatStack(level, cookRice(level), 12, Map.of(nourishment, 6000, comfort, 3600));
        MealSmoke.eat(level, BRAISED_SEA_BREAM.get(), 12, Map.of(nourishment, 7200));
        MealSmoke.eat(level, STEAMED_SEA_BREAM.get(), 10, Map.of(nourishment, 4800, comfort, 6000));
        MealSmoke.eat(level, SWEET_AND_SOUR_GROUPER.get(), 14, Map.of(nourishment, 7200));
        MealSmoke.eat(level, SCALLION_GROUPER.get(), 10, Map.of(nourishment, 6000));
        if ("1".equals(System.getenv("AD_TEST_OLD_GROUPER"))) {
            var chest = (Container) level.getBlockEntity(new BlockPos(15, 251, 1));
            var saved = chest.getItem(0).copy();
            check(saved.is(STEAMED_GROUPER.get()), "old world stack");
            MealSmoke.eatStack(level, saved, 12, Map.of(nourishment, 6000, comfort, 7200));
            LogUtils.getLogger().info("GROUPER UPGRADE PASS | saved stack, Nourishment I 6000, Comfort I 7200");
        }
        LogUtils.getLogger().info("BREAM PASS | {} candidates per slot, 6 dishes, actual pot, effects and basket",
                ForgeRegistries.ITEMS.getValues().size());
    }

    private static ItemStack cookRice(ServerLevel level) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 16);
        var area = new AABB(pos).inflate(3);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "test area");
        level.setBlockAndUpdate(pos, ModBlocks.COOKING_POT.get().defaultBlockState());
        var pot = (CookingPotBlockEntity) level.getBlockEntity(pos);
        var inv = pot.getInventory();
        int container = CookingPotBlockEntity.CONTAINER_SLOT;
        int output = CookingPotBlockEntity.OUTPUT_SLOT;
        try {
            inv.setStackInSlot(0, new ItemStack(KOMBU_DASHI.get(), 2));
            inv.setStackInSlot(1, new ItemStack(RAW_SEA_BREAM.get(), 2));
            inv.setStackInSlot(2, new ItemStack(RICE.get(), 2));
            level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
            for (int batch = 1; batch <= 2; batch++) {
                for (int i = 0; i < 199; i++) CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
                check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).getCount() == batch - 1
                        && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "early output");
                CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
                for (int i = 0; i < 3; i++) check(inv.getStackInSlot(i).getCount() == 2 - batch, "ingredient count");
                check(pot.getMeal().is(TAI_MESHI.get()) && pot.getMeal().getCount() == 1
                        && inv.getStackInSlot(output).getCount() == batch - 1, "waiting for bowl");
                var drops = level.getEntitiesOfClass(ItemEntity.class, area);
                check(drops.size() == 1 && drops.get(0).getItem().is(Items.BOWL)
                        && drops.get(0).getItem().getCount() == 1, "one stock bowl");
                // Use the actual ejected bowl for serving, without supplying any additional bowls.
                inv.setStackInSlot(container, drops.get(0).getItem().split(1));
                drops.get(0).discard();
                if (batch == 1) level.removeBlock(pos.below(), false);
                CookingPotBlockEntity.cookingTick(level, pos, pot.getBlockState(), pot);
                check(pot.getMeal().isEmpty() && inv.getStackInSlot(container).isEmpty()
                        && inv.getStackInSlot(output).is(TAI_MESHI.get()) && inv.getStackInSlot(output).getCount() == batch,
                        "reuse stock bowl");
                if (batch == 1) level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
            }
            var result = inv.extractItem(output, 64, false);
            for (int i = 0; i < inv.getSlots(); i++) check(inv.getStackInSlot(i).isEmpty(), "extra item");
            check(level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "extra remainder");
            LogUtils.getLogger().info("TAI MESHI PASS | 2 stock bowls ejected and reused, 2 servings, no leftovers");
            return result;
        } finally {
            pot.clearContent();
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Bream/grouper: " + message);
    }
}
