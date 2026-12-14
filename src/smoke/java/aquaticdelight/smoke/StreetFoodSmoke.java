package aquaticdelight.smoke;

import aquaticdelight.basket.BasketStorage;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static aquaticdelight.registry.ModItems.*;
import static aquaticexpansion.registry.ModItems.RAW_OYSTER;
import static vectorwing.farmersdelight.common.registry.ModItems.COD_SLICE;
import static vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH;

final class StreetFoodSmoke {
    static void run(ServerLevel level) {
        var omelette = OYSTER_OMELETTE.get();
        var chips = FISH_AND_CHIPS.get();
        var dashi = KOMBU_DASHI.get();
        var basket = new BasketStorage(new ItemStack(FISH_BASKET.get()), () -> {});
        var pots = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get()).stream()
                .filter(r -> r.getId().getNamespace().equals("aquatic_delight")).toList();
        check(basket.getContainerSize() > 0, "basket layout");
        for (var item : List.of(omelette, chips, dashi, TAKOYAKI.get())) {
            check(basket.space(new ItemStack(item)) == 0 && basket.insert(new ItemStack(item)) == 0, "basket " + item);
            var sources = level.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.getResultItem(level.registryAccess()).is(item)).toList();
            check(sources.size() == 1 && pots.contains(sources.get(0)), "exclusive pot recipe " + item);
        }
        var inventory = FakePlayerFactory.getMinecraft(level).getInventory();
        inventory.clearContent();
        SkewerSmoke.eat(level, omelette, 8, 0.8F);
        SkewerSmoke.eat(level, chips, 8, 0.8F);
        SkewerSmoke.eat(level, TAKOYAKI.get(), 7, 0.8F);
        check(inventory.countItem(Items.PAPER) == 0 && inventory.countItem(Items.BOWL) == 0, "packaging");
        MealSmoke.eat(level, dashi, 2, Map.of(ModEffects.COMFORT.get(), 2400));
        var remainder = new ItemStack(dashi).getCraftingRemainingItem();
        check(remainder.is(Items.BOWL) && remainder.getCount() == 1, "dashi remainder");

        var tag = TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:fish_and_chips_ingredients"));
        Set<Item> slices = Set.of(COD_SLICE.get(), SEA_BREAM_SLICE.get(), GROUPER_SLICE.get(), TOOTHFISH_SLICE.get(),
                SHARK_SLICE.get(), PARROTFISH_SLICE.get(), ANGLERFISH_SLICE.get(), SAILFISH_SLICE.get());
        var cod = COD_SLICE.get();
        var oyster = RAW_OYSTER.get();
        var potato = Items.POTATO;
        var egg = Items.EGG;
        var dough = WHEAT_DOUGH.get();
        var onion = CHOPPED_SCALLIONS.get();
        var kelp = Items.DRIED_KELP;
        var flakes = BONITO_FLAKES.get();
        for (Item candidate : ForgeRegistries.ITEMS.getValues()) {
            check(new ItemStack(candidate).is(tag) == slices.contains(candidate), "tag " + candidate);
            MealSmoke.matches(level, pots, slices.contains(candidate) ? chips : null, cod, potato, candidate, egg, potato);
            MealSmoke.matches(level, pots, candidate == potato ? chips : null, cod, potato, cod, egg, candidate);
            MealSmoke.matches(level, pots, candidate == oyster ? omelette : null, oyster, onion, candidate, egg, dough);
            MealSmoke.matches(level, pots, candidate == onion ? omelette : null, oyster, candidate, oyster, egg, dough);
            MealSmoke.matches(level, pots, candidate == kelp ? dashi : null, candidate, flakes);
            MealSmoke.matches(level, pots, candidate == flakes ? dashi : null, kelp, candidate);
        }
        for (Item first : slices) for (Item second : slices) {
            MealSmoke.matches(level, pots, chips, first, second, potato, potato, egg);
        }
        MealSmoke.matches(level, pots, null, oyster, oyster, onion, egg);
        MealSmoke.matches(level, pots, null, oyster, oyster, onion, egg, dough, Items.PAPER);
        MealSmoke.matches(level, pots, null, cod, cod, potato, potato);
        MealSmoke.matches(level, pots, null, cod, cod, potato, potato, egg, dough);
        MealSmoke.matches(level, pots, null, cod, cod, potato, potato, egg, Items.PAPER);
        MealSmoke.matches(level, pots, null, flakes, kelp, Items.BOWL);
        MealSmoke.cookFor(level, 200, omelette, dough, oyster, egg, onion, oyster);
        MealSmoke.cookFor(level, 200, chips, potato, cod, egg, SHARK_SLICE.get(), potato);
        MealSmoke.cookFor(level, 200, chips, cod, potato, potato, cod, egg);
        MealSmoke.cookFor(level, 100, dashi, flakes, kelp);
        LogUtils.getLogger().info("STREET PASS | {} candidates, 64 slice pairs, 4 double cooks, no paper, bowl, Comfort I 2400, basket",
                ForgeRegistries.ITEMS.getValues().size());
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Street food: " + message);
    }
}
