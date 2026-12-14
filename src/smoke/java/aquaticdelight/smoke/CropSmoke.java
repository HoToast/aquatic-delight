package aquaticdelight.smoke;

import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class CropSmoke {
    private final ServerLevel level;
    private final BlockPos pos;

    CropSmoke(ServerLevel level) {
        this.level = level;
        pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
    }

    void run() {
        check(ModItems.ITEMS.getEntries().size() == 127 && ModBlocks.BLOCKS.getEntries().size() == 5, "registry counts");
        check(BlockPos.betweenClosedStream(pos.offset(-5, -2, -5), pos.offset(5, 2, 5)).allMatch(level::isEmptyBlock),
                "test volume must be empty");
        try {
            food(ModItems.SCALLION.get(), 2);
            food(ModItems.CHOPPED_SCALLIONS.get(), 1);
            check(!ModItems.WASABI.get().isEdible() && !ModItems.WASABI_PASTE.get().isEdible(), "non-foods");
            for (var entry : java.util.List.of(ModItems.SCALLION, ModItems.CHOPPED_SCALLIONS, ModItems.WASABI,
                    ModItems.WASABI_PASTE, ModItems.WILD_SCALLIONS, ModItems.WILD_WASABI)) {
                Item item = entry.get();
                ItemStack stack = new ItemStack(item);
                check(stack.getMaxStackSize() == 64, "stack size");
                boolean processed = item == ModItems.CHOPPED_SCALLIONS.get() || item == ModItems.WASABI_PASTE.get();
                check(ComposterBlock.COMPOSTABLES.getFloat(item) == (processed ? 0.30F : 0.65F), "compost rate");
                level.setBlockAndUpdate(pos, Blocks.COMPOSTER.defaultBlockState());
                var result = ComposterBlock.insertItem(null, level.getBlockState(pos), level, stack, pos);
                check(stack.isEmpty() && result.getValue(ComposterBlock.LEVEL) == 1, "compost insertion");
                clear();
            }
            crop(ModBlocks.SCALLIONS.get(), ModItems.SCALLION.get());
            crop(ModBlocks.WASABI.get(), ModItems.WASABI.get());
            wild(ModBlocks.WILD_SCALLIONS.get(), ModItems.SCALLION.get());
            wild(ModBlocks.WILD_WASABI.get(), ModItems.WASABI.get());
            cutting("scallion", ModItems.SCALLION.get(), ModItems.CHOPPED_SCALLIONS.get());
            cutting("wasabi", ModItems.WASABI.get(), ModItems.WASABI_PASTE.get());
            LogUtils.getLogger().info("CROPS PASS | food, compost x6, planting, random ticks, rich farmland, bone meal, "
                    + "age 0-7 drops, Fortune III, shears, wild propagation, knife durability and output");
        } finally {
            clear();
        }
    }

    private void food(Item item, int nutrition) {
        var player = FakePlayerFactory.getMinecraft(level);
        ItemStack stack = new ItemStack(item);
        var properties = stack.getFoodProperties(player);
        check(properties != null && properties.getNutrition() == nutrition
                && properties.getSaturationModifier() == 0.3F && !properties.canAlwaysEat()
                && properties.getEffects().isEmpty(), "ordinary food properties");
        player.getFoodData().setFoodLevel(20);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(!stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "full hunger");
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0);
        stack.finishUsingItem(level, player);
        check(player.getFoodData().getFoodLevel() == 10 + nutrition &&
                Math.abs(player.getFoodData().getSaturationLevel() - nutrition * 0.6F) < 0.0001F, "food gain");
    }

    private boolean applyBoneMeal() {
        return BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, pos, FakePlayerFactory.getMinecraft(level));
    }

    private void plant(Item item) {
        var stack = new ItemStack(item);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);
        var use = new UseOnContext(level, null, InteractionHand.MAIN_HAND, stack, hit);
        check(((BlockItem) item).place(new BlockPlaceContext(use)).consumesAction(), "plant " + item);
    }

    private void crop(CropBlock crop, Item ingredient) {
        var stack = new ItemStack(ingredient);
        check(stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:crops")))
                && !stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:crops/onion")))
                && !stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:vegetables/onion"))),
                "crop tag isolation");
        check(crop.asItem() == ingredient, "seedless crop item");
        int dry = firstStageTrials(crop, 0);
        int wet = firstStageTrials(crop, 7);
        check(wet > dry && dry > 0, "moisture bonus");
        LogUtils.getLogger().info("CROPS growth {} dry={} hydrated={} trials=512", ingredient, dry, wet);
        clear();
        var rich = vectorwing.farmersdelight.common.registry.ModBlocks.RICH_SOIL_FARMLAND.get();
        for (Block block : List.of(Blocks.FARMLAND, rich)) {
            level.setBlockAndUpdate(pos.below(), block.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            plant(ingredient);
            check(level.getBlockState(pos).equals(crop.getStateForAge(0)), "planting " + crop);
            var rng = RandomSource.create(1341);
            for (int i = 0; i < 400 && !crop.isMaxAge(level.getBlockState(pos)); i++) {
                crop.randomTick(level.getBlockState(pos), level, pos, rng);
            }
            check(crop.isMaxAge(level.getBlockState(pos)), "random growth on " + block);
            level.setBlockAndUpdate(pos, crop.getStateForAge(0));
            for (int i = 0; i < 4 && !crop.isMaxAge(level.getBlockState(pos)); i++) {
                check(applyBoneMeal(), "bone meal on " + block);
            }
            check(crop.isMaxAge(level.getBlockState(pos)), "bone meal maturity");
            if (block == rich) {
                // Tick only the hydrated soil, isolating Farmer's Delight's growth boost.
                level.setBlockAndUpdate(pos, crop.getStateForAge(0));
                level.setBlock(pos.below().east(), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
                for (int i = 0; i < 400 && crop.getAge(level.getBlockState(pos)) == 0; i++) {
                    level.getBlockState(pos.below()).randomTick(level, pos.below(), rng);
                }
                level.setBlock(pos.below().east(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                LogUtils.getLogger().info("CROPS rich soil only {} age={}", ingredient, crop.getAge(level.getBlockState(pos)));
                check(crop.getAge(level.getBlockState(pos)) > 0, "rich soil boost");
            }
            clear();
        }
        var fortune = new ItemStack(Items.DIAMOND_HOE);
        fortune.enchant(Enchantments.BLOCK_FORTUNE, 3);
        for (int age = 0; age < 7; age++) {
            check(drops(crop.getStateForAge(age), ItemStack.EMPTY, ingredient) == 1
                    && drops(crop.getStateForAge(age), fortune, ingredient) == 1, "immature " + age);
        }
        Set<Integer> regular = new HashSet<>();
        int max = 0;
        for (int i = 0; i < 128; i++) {
            regular.add(drops(crop.getStateForAge(7), ItemStack.EMPTY, ingredient));
            max = Math.max(max, drops(crop.getStateForAge(7), fortune, ingredient));
        }
        check(regular.equals(Set.of(2, 3, 4)) && max > 4 && max <= 7, "mature yield");
        LogUtils.getLogger().info("CROPS harvest {} ordinary={} fortuneMax={}", ingredient, regular, max);
    }

    private int firstStageTrials(CropBlock crop, int moisture) {
        var random = RandomSource.create(20261212);
        level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, moisture));
        int grew = 0;
        for (int i = 0; i < 512; i++) {
            BlockState seedling = crop.getStateForAge(0);
            level.setBlock(pos, seedling, Block.UPDATE_CLIENTS);
            seedling.randomTick(level, pos, random);
            grew += crop.getAge(level.getBlockState(pos));
        }
        return grew;
    }

    private int drops(BlockState state, ItemStack tool, Item expected) {
        var items = Block.getDrops(state, level, pos, null, null, tool);
        check(items.size() == 1 && items.get(0).is(expected), "unexpected drops for " + state + ": " + items);
        return items.get(0).getCount();
    }

    private void wild(Block block, Item ingredient) {
        var state = block.defaultBlockState();
        check(!state.hasProperty(CropBlock.AGE), "wild age");
        for (var tool : List.of(ItemStack.EMPTY, new ItemStack(Items.IRON_HOE),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()))) {
            check(drops(state, tool, ingredient) == 1, "wild harvest");
        }
        check(drops(state, new ItemStack(Items.SHEARS), block.asItem()) == 1, "shears");
        BlockState soil = block == ModBlocks.WILD_WASABI.get() ? Blocks.CLAY.defaultBlockState()
                : Blocks.GRASS_BLOCK.defaultBlockState();
        BlockPos.betweenClosedStream(pos.offset(-4, -1, -4), pos.offset(4, -1, 4))
                .forEach(p -> level.setBlockAndUpdate(p.immutable(), soil));
        plant(block.asItem());
        check(level.getBlockState(pos).is(block), "dry decoration");
        for (int i = 0; i < 12; i++) applyBoneMeal();
        long plants = BlockPos.betweenClosedStream(pos.offset(-4, 0, -4), pos.offset(4, 0, 4))
                .filter(p -> level.getBlockState(p).is(block)).count();
        check(plants > 1, "wild propagation");
        clear();
    }

    private void cutting(String name, Item input, Item output) {
        var id = ResourceLocation.fromNamespaceAndPath("aquatic_delight", "cutting/" + name);
        var recipe = (CuttingBoardRecipe) level.getRecipeManager().byKey(id).orElseThrow();
        for (var tool : java.util.List.of(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get(),
                ModItems.SEA_PLATINUM_KNIFE.get())) {
            cutting(name, input, output, recipe, new ItemStack(tool));
        }
    }

    private void cutting(String name, Item input, Item output, CuttingBoardRecipe recipe, ItemStack knife) {
        check(recipe.getTool().test(knife) && !recipe.getTool().test(new ItemStack(Items.STICK)), "knife filter");
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState());
        var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
        board.addItem(new ItemStack(input));
        check(board.processStoredItemUsingTool(knife, null) && board.isEmpty() && knife.getDamageValue() == 1,
                "cutting and tool damage");
        var results = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
        check(results.size() == 1 && results.get(0).getItem().is(output) && results.get(0).getItem().getCount() == 2,
                "cutting output " + name);
        results.get(0).discard();
        clear();
    }

    private void clear() {
        for (int y = 0; y >= -1; --y) {
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, y, -4), pos.offset(4, y, 4))) {
                if (!level.isEmptyBlock(p)) level.setBlockAndUpdate(p.immutable(), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new IllegalStateException("Crop smoke failure: " + label);
    }
}
