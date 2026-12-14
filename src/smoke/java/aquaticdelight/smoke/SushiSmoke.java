package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.List;
import java.util.UUID;

import static vectorwing.farmersdelight.common.registry.ModItems.*;

final class SushiSmoke {
    private static final Item ROLL = ModItems.CRAB_LEG_SUSHI_ROLL.get();
    private static final Item SUSHI = ModItems.CRAB_LEG_SUSHI.get();
    private static final Item LEG = aquaticexpansion.registry.ModItems.COOKED_KING_CRAB_LEG.get();

    static void run(ServerLevel level) {
        var player = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("edcc0167-c7fa-4048-88cb-c3ae6426819d"), "SushiQA"));
        boolean legacy = ForgeRegistries.ITEMS.containsKey(ResourceLocation.parse("aquatic_expansion:raw_king_crab_body"));
        var recipes = level.getRecipeManager();
        var id = ResourceLocation.parse("aquatic_delight:crab_leg_sushi_roll");
        var craft = recipes.byKey(id);
        check(craft.isPresent() != legacy, "snow/king version guard");
        for (var item : List.of(ROLL, SUSHI)) {
            var sources = recipes.getRecipes().stream()
                    .filter(r -> r.getResultItem(level.registryAccess()).is(item)).toList();
            check(sources.size() == (item == ROLL && legacy ? 0 : 1), "alternative recipe " + item);
            if (item == SUSHI) check(sources.get(0).getId().equals(
                    ResourceLocation.parse("aquatic_delight:cutting/crab_leg_sushi_roll")), "cutting only");
        }

        var grid = grid(player, LEG, 0);
        if (legacy) {
            check(recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).isEmpty(), "king crab must fail");
        } else {
            var shaped = (ShapedRecipe) craft.orElseThrow();
            check(shaped.getWidth() == 3 && shaped.getHeight() == 2
                    && !shaped.canCraftInDimensions(2, 2), "shape");
            for (var item : ForgeRegistries.ITEMS.getValues()) {
                grid.setItem(1, new ItemStack(item));
                check(shaped.matches(grid, level) == (item == LEG), "unexpected center " + item);
            }
            grid.setItem(1, new ItemStack(LEG));
            grid.setItem(7, new ItemStack(ModItems.WASABI.get()));
            check(!shaped.matches(grid, level), "extra ingredient");
            take(level, player, LEG, ROLL, 0);
            take(level, player, LEG, ROLL, 3);
        }
        take(level, player, Items.CARROT, KELP_ROLL.get(), 0);
        eat(player, ROLL, 14);
        eat(player, SUSHI, 7);
        cut(level, player);
        LogUtils.getLogger().info("SUSHI PASS | legacy={} craft={} center candidates={} bowls=2, original kelp, "
                        + "14/7 saturationMod=0.8 duration=32, 6 knives x3, mallet and stick rejected",
                legacy, craft.isPresent(), legacy ? 0 : ForgeRegistries.ITEMS.getValues().size());
    }

    private static TransientCraftingContainer grid(ServerPlayer player, Item center, int offset) {
        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        grid.setItem(offset, new ItemStack(COOKED_RICE.get()));
        grid.setItem(offset + 1, new ItemStack(center));
        grid.setItem(offset + 2, new ItemStack(COOKED_RICE.get()));
        for (int i = 3; i < 6; i++) grid.setItem(offset + i, new ItemStack(Items.DRIED_KELP));
        return grid;
    }

    private static void take(ServerLevel level, ServerPlayer player, Item center, Item expected, int offset) {
        var grid = grid(player, center, offset);
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var result = recipe.assemble(grid, level.registryAccess());
        check(result.is(expected) && result.getCount() == 1, "craft " + center);
        int bowls = player.getInventory().countItem(Items.BOWL);
        new ResultSlot(player, grid, new ResultContainer(), 0, 0, 0).onTake(player, result);
        for (int i = 0; i < 9; i++) {
            var stack = grid.getItem(i);
            check(i == offset || i == offset + 2 ? stack.is(Items.BOWL) && stack.getCount() == 1
                    : stack.isEmpty(), "remainder " + i);
        }
        check(player.getInventory().countItem(Items.BOWL) == bowls, "duplicate bowls");
    }

    private static void eat(ServerPlayer player, Item item, int hunger) {
        var stack = new ItemStack(item);
        var food = stack.getFoodProperties(player);
        check(food != null && food.getNutrition() == hunger && food.getSaturationModifier() == 0.8F
                && !food.canAlwaysEat() && food.getEffects().isEmpty() && stack.getMaxStackSize() == 64
                && stack.getUseDuration() == 32 && stack.getRarity() == Rarity.COMMON
                && !stack.hasCraftingRemainingItem() && !ComposterBlock.COMPOSTABLES.containsKey(item), "food " + item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.getFoodData().setFoodLevel(20);
        check(!stack.use(player.level(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "full");
        player.getFoodData().setFoodLevel(6);
        player.getFoodData().setSaturation(0);
        check(stack.use(player.level(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "hungry");
        player.stopUsingItem();
        check(stack.finishUsingItem(player.level(), player).isEmpty() && player.getActiveEffects().isEmpty()
                && player.getFoodData().getFoodLevel() == 6 + hunger
                && Math.abs(player.getFoodData().getSaturationLevel() - Math.min(6 + hunger, 1.6F * hunger)) < 0.0001F
                && player.getInventory().countItem(Items.BOWL) == 0, "eat " + item);
    }

    private static void cut(ServerLevel level, ServerPlayer player) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var area = new AABB(pos).inflate(2);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "test area");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            board.addItem(new ItemStack(ROLL));
            for (var bad : List.of(ModItems.MEAT_MALLET.get(), Items.STICK)) {
                var tool = new ItemStack(bad);
                check(!board.processStoredItemUsingTool(tool, player) && board.getStoredItem().is(ROLL)
                        && !tool.isDamaged() && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "reject " + bad);
            }
            board.removeItem();
            for (var input : List.of(ROLL, KELP_ROLL.get())) {
                for (var knife : List.of(FLINT_KNIFE.get(), IRON_KNIFE.get(), GOLDEN_KNIFE.get(), DIAMOND_KNIFE.get(),
                        NETHERITE_KNIFE.get(), ModItems.SEA_PLATINUM_KNIFE.get())) {
                    var tool = new ItemStack(knife);
                    player.setItemInHand(InteractionHand.MAIN_HAND, tool);
                    board.addItem(new ItemStack(input));
                    check(board.processStoredItemUsingTool(tool, player) && board.isEmpty()
                            && tool.getDamageValue() == 1, "cut " + knife);
                    var drops = level.getEntitiesOfClass(ItemEntity.class, area);
                    check(drops.size() == 1 && drops.get(0).getItem().getCount() == 3
                            && drops.get(0).getItem().is(input == ROLL ? SUSHI : KELP_ROLL_SLICE.get()), "yield " + knife);
                    drops.get(0).discard();
                }
            }
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static void check(boolean ok, String detail) {
        if (!ok) throw new IllegalStateException("Crab leg sushi: " + detail);
    }
}
