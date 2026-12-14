package aquaticdelight.smoke;

import aquaticdelight.basket.BluefinBasketSmoke;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.UUID;

import static aquaticdelight.registry.ModItems.*;
import static vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE;
import static vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.ONION;
import static vectorwing.farmersdelight.common.registry.ModItems.TOMATO;

public final class BluefinSmoke {
    private static final ResourceLocation RAW = ResourceLocation.parse("aquatic_expansion:raw_tuna_steak");

    public static boolean hasSteak() {
        return ForgeRegistries.ITEMS.containsKey(RAW);
    }

    static void run(ServerLevel level) {
        var slice = BLUEFIN_TUNA_SLICE.get();
        var cooked = COOKED_BLUEFIN_TUNA_SLICE.get();
        var nigiri = BLUEFIN_TUNA_NIGIRI.get();
        var aburi = ABURI_BLUEFIN_TUNA_NIGIRI.get();
        var manager = level.getRecipeManager();
        if (!hasSteak()) {
            check(manager.getRecipes().stream().noneMatch(r -> r.getId().getPath().contains("tuna_steak")), "orphan steak");
            check(tagged(slice, "raw_fish_meat"), "legacy tag");
            BluefinBasketSmoke.legacy();
            LogUtils.getLogger().info("BLUEFIN LEGACY PASS | absent steaks, no dangling recipes, tags and basket intact");
            return;
        }
        var raw = ForgeRegistries.ITEMS.getValue(RAW);
        var steak = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("aquatic_expansion:cooked_tuna_steak"));
        for (var item : List.of(raw, steak)) {
            var food = item.getDefaultInstance().getFoodProperties(null);
            LogUtils.getLogger().info("BLUEFIN BASE {} hunger={} modifier={}", item, food.getNutrition(), food.getSaturationModifier());
        }
        var fish = new SimpleContainer(new ItemStack(raw));
        var result = manager.getRecipeFor(RecipeType.SMELTING, fish, level).orElseThrow().assemble(fish, level.registryAccess());
        check(result.is(steak) && result.getCount() == 1, "steak route");
        SkewerSmoke.eat(level, slice, 3, 0.3F);
        SkewerSmoke.eat(level, cooked, 5, 0.8F);
        SkewerSmoke.eat(level, nigiri, 9, 0.6F);
        SkewerSmoke.eat(level, aburi, 9, 0.9F);
        NigiriSmoke.cook(level, slice, cooked, 0.2F, 0);
        sushi(level, slice, nigiri);
        sushi(level, cooked, aburi);
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()), "board site");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            var mallet = new ItemStack(MEAT_MALLET.get());
            for (var knife : List.of(IRON_KNIFE.get(), SEA_PLATINUM_KNIFE.get())) {
                var tool = new ItemStack(knife);
                MalletSmoke.process(level, board, tool, raw, slice, 2, 0);
                MalletSmoke.process(level, board, tool, steak, cooked, 2, 0);
            }
            MalletSmoke.process(level, board, mallet, raw, FISH_PASTE.get(), 2, 0);
            for (int i = 0; i < 2; i++) MalletSmoke.process(level, board, mallet, slice, FISH_PASTE.get(), 1, 0);
            for (var bad : List.of(steak, cooked, nigiri, aburi)) MalletSmoke.reject(level, board, bad, mallet);
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
        var pots = manager.getAllRecipesFor(ModRecipeTypes.COOKING.get());
        for (var item : List.of(raw, slice, steak, cooked, nigiri, aburi)) {
            boolean fresh = item == raw || item == slice;
            check(tagged(item, "raw_fish_meat") == fresh && tagged(item, "raw_fish_slices") == (item == slice)
                    && !tagged(item, "fish_and_chips_ingredients") && !tagged(item, "fish_skewer_ingredients"), "tags " + item);
            MealSmoke.matches(level, pots, fresh ? BOUILLABAISSE.get() : null, item, Items.COD, ONION.get(), Items.SALMON, TOMATO.get());
            MealSmoke.matches(level, pots, fresh ? SEAFOOD_FRIED_RICE.get() : null, RICE.get(), item, Items.EGG, CHOPPED_SCALLIONS.get());
            MealSmoke.matches(level, pots, item == slice ? SEAFOOD_PAELLA.get() : null, TOMATO.get(), RICE.get(), item,
                    aquaticexpansion.registry.ModItems.RAW_OYSTER.get(), CRAB_MEAT.get());
            for (String id : List.of("skipjack_tuna_nigiri", "aburi_skipjack_tuna_nigiri", "raw_skipjack_tuna_skewer",
                    "dried_bonito_from_smoking")) {
                manager.byKey(ResourceLocation.parse("aquatic_delight:" + id)).ifPresent(r ->
                        check(r.getIngredients().stream().noneMatch(i -> i.test(new ItemStack(item))), "exclusive " + id));
            }
        }
        BluefinBasketSmoke.run(level, raw, slice, List.of(steak, cooked, nigiri, aburi));
        LogUtils.getLogger().info("BLUEFIN SERVER PASS | food, 3 devices, boards, 2 sushi, bowls, pots, migration and pickup");
    }

    private static void sushi(ServerLevel level, Item fish, Item sushi) {
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "BluefinQA"));
        var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        grid.setItem(0, new ItemStack(fish));
        grid.setItem(2, new ItemStack(COOKED_RICE.get()));
        grid.setItem(3, new ItemStack(fish));
        var recipes = level.getRecipeManager();
        var recipe = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var output = recipe.assemble(grid, level.registryAccess());
        var left = recipe.getRemainingItems(grid);
        check(output.is(sushi) && output.getCount() == 2 && left.get(2).is(Items.BOWL) && left.get(2).getCount() == 1
                && left.stream().filter(s -> !s.isEmpty()).count() == 1, "ordinary craft " + sushi);
        check(recipes.getRecipes().stream().filter(r -> r.getResultItem(level.registryAccess()).is(sushi)).count() == 1, "alternative");
        for (var candidate : ForgeRegistries.ITEMS.getValues()) {
            grid.setItem(0, new ItemStack(candidate));
            check(recipe.matches(grid, level) == (candidate == fish), "fish substitution " + candidate);
        }
        grid.setItem(0, new ItemStack(fish));
        grid.setItem(2, new ItemStack(RICE.get()));
        check(!recipe.matches(grid, level), "rice");
        NigiriSmoke.batch(player, player.inventoryMenu, 4, fish, sushi);
        NigiriSmoke.batch(player, new CraftingMenu(40, player.getInventory(),
                ContainerLevelAccess.create(level, player.blockPosition())), 9, fish, sushi);
    }

    private static boolean tagged(Item item, String name) {
        return new ItemStack(item).is(TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:" + name)));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Bluefin " + message);
    }
}
