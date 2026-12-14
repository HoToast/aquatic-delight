package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

final class FishSmoke {
    private static final String AE = "aquatic_expansion:";
    private static final String AD = "aquatic_delight:";

    private record Cut(String input, String output, int count, int hunger, boolean boneMeal) {
        ResourceLocation id() {
            return ResourceLocation.parse(AD + "cutting/" + input);
        }
    }

    private static final List<Cut> CUTS = List.of(
            new Cut("raw_mackerel", AD + "mackerel_slice", 2, 1, true),
            new Cut("raw_skipjack_tuna", AD + "skipjack_tuna_slice", 3, 2, true),
            new Cut("sailfish_fillet", AD + "sailfish_slice", 2, 2, false),
            new Cut("raw_shark_steak", AD + "shark_slice", 2, 2, false),
            new Cut("raw_grouper_fillet", AD + "grouper_slice", 2, 2, false),
            new Cut("raw_sea_bream", AD + "sea_bream_slice", 2, 1, true),
            new Cut("raw_parrotfish", AD + "parrotfish_slice", 2, 1, true),
            new Cut("toothfish_fillet", AD + "toothfish_slice", 2, 2, false),
            new Cut("raw_hairtail", AD + "hairtail_cut", 3, 1, true),
            new Cut("raw_barracuda", AD + "barracuda_cut", 3, 1, true),
            new Cut("raw_anglerfish", AD + "anglerfish_slice", 2, 1, true),
            new Cut("raw_grouper", AE + "raw_grouper_fillet", 2, 0, true));

    private static final List<Cut> COOKED = CUTS.stream().map(raw -> new Cut(
            "cooked_" + raw.input.replaceFirst("^raw_", ""),
            raw.hunger == 0 ? AE + "cooked_grouper_fillet" : raw.output.replace(AD, AD + "cooked_"),
            raw.count, 0, raw.boneMeal)).toList();

    static void run(ServerLevel level) {
        Set<Item> slices = new HashSet<>(List.of(item("farmersdelight:cod_slice"), item("farmersdelight:salmon_slice")));
        Set<Item> cuts = new HashSet<>();
        Set<Item> meat = new HashSet<>(List.of(Items.COD, Items.SALMON, item(AE + "raw_catfish"),
                item(AE + "raw_sturgeon"), item(AE + "raw_marine_angelfish")));
        var recipes = level.getRecipeManager();
        for (Cut spec : CUTS) {
            Item input = item(AE + spec.input);
            Item output = item(spec.output);
            var raw = input.getDefaultInstance().getFoodProperties(null);
            LogUtils.getLogger().info("FISH RAW {} hunger={} modifier={} saturation={} effects={}", spec.input,
                    raw.getNutrition(), raw.getSaturationModifier(), raw.getNutrition() * raw.getSaturationModifier() * 2,
                    raw.getEffects().size());
            meat.add(input);
            var recipe = (CuttingBoardRecipe) recipes.byKey(spec.id()).orElseThrow();
            ItemStack[] options = recipe.getIngredients().get(0).getItems();
            check(recipe.getIngredients().size() == 1 && options.length == 1 && options[0].is(input)
                    && !recipe.getTool().test(new ItemStack(Items.STICK))
                    && recipe.getRollableResults().stream().allMatch(r -> r.getChance() == 1), spec.input);
            if (spec.hunger == 0) continue; // Whole grouper produces Aquatic Expansion fillets.
            (spec.output.endsWith("_cut") ? cuts : slices).add(output);
            eat(level, output, spec.hunger);
            var sources = recipes.getRecipes().stream().filter(r -> r instanceof CuttingBoardRecipe board
                            ? board.getResults().stream().anyMatch(stack -> stack.is(output))
                            : r.getResultItem(level.registryAccess()).is(output))
                    .map(r -> r.getId()).collect(Collectors.toSet());
            check(sources.equals(Set.of(spec.id())), "unexpected sources " + sources);
        }
        slices.add(ModItems.BLUEFIN_TUNA_SLICE.get());
        if (BluefinSmoke.hasSteak()) meat.add(item(AE + "raw_tuna_steak"));
        meat.addAll(slices);
        meat.addAll(cuts);
        tag("raw_fish_slices", slices);
        tag("raw_fish_cuts", cuts);
        tag("raw_fish_meat", meat);
        check(ModItems.FISH_PORTIONS.size() == 12, "fish registration");
        var original = recipes.byKey(ResourceLocation.parse(AE + "grouper_fillet_from_whole")).orElseThrow();
        var fillets = original.getResultItem(level.registryAccess());
        check(fillets.is(item(AE + "raw_grouper_fillet")) && fillets.getCount() == 2, "existing grouper recipe");
        for (var cutsToCheck : List.of(CUTS, COOKED)) {
            exerciseBoard(level, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()), cutsToCheck);
            exerciseBoard(level, new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get()), cutsToCheck);
        }
        LogUtils.getLogger().info("COOKED BOARD PASS | 12 recipes, 13 operations per knife, both grouper stages");
        LogUtils.getLogger().info("FISH SERVER PASS | 11 foods, 12 recipes, 13 operations, exact fish tags, original recipe");
    }

    private static void eat(ServerLevel level, Item item, int hunger) {
        var player = FakePlayerFactory.getMinecraft(level);
        var stack = new ItemStack(item);
        var food = stack.getFoodProperties(player);
        check(food != null && food.getNutrition() == hunger && food.getSaturationModifier() == 0.3F
                && food.getEffects().isEmpty() && !food.canAlwaysEat() && stack.getUseDuration() == 32
                && stack.getRarity() == Rarity.COMMON && stack.getMaxStackSize() == 64
                && !stack.hasCraftingRemainingItem() && !ComposterBlock.COMPOSTABLES.containsKey(item), "food " + item);
        for (String type : List.of("cod", "salmon")) {
            check(!stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:raw_fishes/" + type))), type);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.getFoodData().setFoodLevel(20);
        check(!stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "full " + item);
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0);
        check(stack.finishUsingItem(level, player).isEmpty() && player.getFoodData().getFoodLevel() == 10 + hunger
                && Math.abs(player.getFoodData().getSaturationLevel() - 0.6F * hunger) < 0.0001F, "eating " + item);
    }

    private static void tag(String path, Set<Item> expected) {
        var key = TagKey.create(Registries.ITEM, ResourceLocation.parse(AD + path));
        var actual = ForgeRegistries.ITEMS.tags().getTag(key).stream().collect(Collectors.toSet());
        check(actual.equals(expected), path + " " + actual);
    }

    private static void exerciseBoard(ServerLevel level, ItemStack knife, List<Cut> cuts) {
        BlockPos pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var area = new AABB(pos).inflate(2);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "test area");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            for (Cut spec : cuts) {
                if (spec.input.endsWith("_grouper_fillet")) continue;
                var result = cut(level, area, board, knife, spec, new ItemStack(item(AE + spec.input), 2));
                if (spec.input.endsWith("_grouper")) {
                    var next = cuts.stream().filter(c -> c.input.endsWith("_grouper_fillet")).findFirst().orElseThrow();
                    int total = 0;
                    while (!result.isEmpty()) total += cut(level, area, board, knife, next, result.split(1)).getCount();
                    check(total == 4, "grouper chain");
                }
            }
            check(knife.getDamageValue() == 13, "total tool damage");
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static ItemStack cut(ServerLevel level, AABB area, CuttingBoardBlockEntity board,
                                 ItemStack knife, Cut spec, ItemStack input) {
        int damage = knife.getDamageValue();
        var player = FakePlayerFactory.getMinecraft(level);
        var pos = board.getBlockPos();
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        var state = board.getBlockState();
        player.setItemInHand(InteractionHand.MAIN_HAND, input);
        check(state.use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction(), "place " + spec.input);
        // FD 1.3.4 can store a stack. Count the remainder in both the hand and the board.
        int before = board.getStoredItem().getCount();
        int inHand = player.getMainHandItem().getCount();
        check(before > 0 && before + inHand == input.getCount(), "stored " + spec.input);
        player.setItemInHand(InteractionHand.MAIN_HAND, knife);
        check(state.use(level, player, InteractionHand.MAIN_HAND, hit).consumesAction()
                && board.getStoredItem().getCount() == before - 1 && knife.getDamageValue() == damage + 1,
                "board " + spec.input + " remaining=" + board.getStoredItem() + " damage=" + knife.getDamageValue());
        if (!board.isEmpty()) board.removeItem();
        var drops = level.getEntitiesOfClass(ItemEntity.class, area);
        ItemStack main = ItemStack.EMPTY;
        int boneMeal = 0;
        for (var drop : drops) {
            var stack = drop.getItem();
            if (stack.is(Items.BONE_MEAL)) boneMeal += stack.getCount();
            else if (stack.is(item(spec.output))) main = stack.copy();
            drop.discard();
        }
        check(drops.size() == (spec.boneMeal ? 2 : 1) && boneMeal == (spec.boneMeal ? 1 : 0)
                && main.getCount() == spec.count, "drops " + spec.input + " " + drops);
        LogUtils.getLogger().info("FISH CUT {} -> {} bone_meal={} wear={}", spec.input, main, boneMeal, damage + 1);
        return main;
    }

    private static Item item(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(id));
        check(item != null && item != Items.AIR, id);
        return item;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Fish smoke failed: " + message);
    }
}
