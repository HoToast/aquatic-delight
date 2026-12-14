package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.stream.Collectors;

final class SkewerSmoke {
    private static final String AD = "aquatic_delight:";
    private static final String AE = "aquatic_expansion:";
    private static final List<String> FISH = List.of(AE + "raw_mackerel", "minecraft:cod", "minecraft:salmon",
            AE + "raw_marine_angelfish", AE + "raw_parrotfish");
    private static final List<String> STICKS = List.of("minecraft:stick", "minecraft:bamboo");
    private static final List<String> ONIONS = List.of(AD + "scallion", AD + "chopped_scallions");
    private record Pair(String name, List<String> inputs, int rawHunger, int grilledHunger) {
        Item raw() { return item(AD + "raw_" + name + "_skewer"); }
        Item grilled() { return item(AD + "grilled_" + name + "_skewer"); }
    }

    static void run(ServerLevel level) {
        tag("skewers", STICKS);
        tag("scallion_ingredients", ONIONS);
        tag("fish_skewer_ingredients", FISH);
        var pairs = List.of(new Pair("fish", FISH, 4, 7),
                new Pair("cuttlefish", List.of(AE + "raw_cuttlefish"), 5, 8),
                new Pair("sea_bream", List.of(AE + "raw_sea_bream"), 5, 9),
                new Pair("skipjack_tuna", List.of(AE + "raw_skipjack_tuna"), 5, 10));
        var recipes = level.getRecipeManager();
        var crafts = recipes.getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(r -> r.getId().getNamespace().equals("aquatic_delight")
                        && r.getId().getPath().endsWith("_skewer")).toList();
        check(crafts.size() == 7 && crafts.stream().allMatch(r -> r instanceof ShapelessRecipe), "shapeless count");
        check(ModItems.SKEWERS.size() == 14, "item count");
        var player = FakePlayerFactory.getMinecraft(level);
        for (Pair pair : pairs) {
            eat(level, pair.raw(), pair.rawHunger, 0.3F);
            eat(level, pair.grilled(), pair.grilledHunger, 0.8F);
            for (String input : pair.inputs) {
                var main = item(input);
                var direct = recipes.getRecipeFor(RecipeType.SMELTING,
                        new SimpleContainer(new ItemStack(main)), level).orElseThrow();
                var cooked = direct.getResultItem(level.registryAccess());
                LogUtils.getLogger().info("SKEWER BASE {} {} -> {} {}", input, food(main), cooked, food(cooked.getItem()));
                for (String stick : STICKS) for (String onion : ONIONS) for (int size : List.of(2, 3)) {
                    var grid = new TransientCraftingContainer(player.inventoryMenu, size, size);
                    grid.setItem(0, new ItemStack(size == 2 ? item(stick) : item(onion), 2));
                    grid.setItem(size, new ItemStack(main, 2));
                    grid.setItem(size * size - 1, new ItemStack(size == 2 ? item(onion) : item(stick), 2));
                    var match = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
                    var result = match.assemble(grid, level.registryAccess());
                    check(match.getId().equals(ForgeRegistries.ITEMS.getKey(pair.raw())) && result.is(pair.raw())
                            && result.getCount() == 1 && !result.hasTag()
                            && crafts.stream().filter(r -> r.matches(grid, level)).count() == 1, input);
                    new ResultSlot(player, grid, new ResultContainer(), 0, 0, 0).onTake(player, result);
                    check(grid.getItem(0).getCount() == 1 && grid.getItem(size).getCount() == 1
                            && grid.getItem(size * size - 1).getCount() == 1, "consumption " + input);
                }
            }
            cook(level, pair, RecipeType.SMELTING, 200, 0.35F);
            cook(level, pair, RecipeType.SMOKING, 100, 0.35F);
            cook(level, pair, RecipeType.CAMPFIRE_COOKING, 600, 0);
        }
        // Sweep every registered item as a possible main ingredient, including all processed fish.
        var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        grid.setItem(0, new ItemStack(Items.BAMBOO));
        grid.setItem(1, new ItemStack(ModItems.SCALLION.get()));
        int rejected = 0;
        for (var entry : ForgeRegistries.ITEMS.getEntries()) {
            String id = entry.getKey().location().toString();
            if (pairs.stream().anyMatch(p -> p.inputs.contains(id))) continue;
            grid.setItem(2, new ItemStack(entry.getValue()));
            check(crafts.stream().noneMatch(r -> r.matches(grid, level)), "unexpected main ingredient " + id);
            rejected++;
        }
        for (Pair pair : pairs) {
            grid.setItem(2, new ItemStack(item(pair.inputs.get(0))));
            for (String bad : List.of("farmersdelight:onion", AD + "wasabi", AD + "wasabi_paste", "minecraft:air")) {
                grid.setItem(1, new ItemStack(item(bad)));
                check(crafts.stream().noneMatch(r -> r.matches(grid, level)), "unexpected seasoning " + bad);
            }
            grid.setItem(1, new ItemStack(ModItems.SCALLION.get()));
            grid.setItem(3, new ItemStack(Items.CARROT));
            check(crafts.stream().noneMatch(r -> r.matches(grid, level)), "fourth ingredient");
            grid.setItem(3, ItemStack.EMPTY);
        }
        LogUtils.getLogger().info("SKEWER PASS | 8 foods, 64 crafts, 12 cooking runs, {} excluded main items", rejected);
    }

    private static String food(Item item) {
        var food = item.getDefaultInstance().getFoodProperties(null);
        return food.getNutrition() + "/" + food.getSaturationModifier() + "/"
                + 2 * food.getNutrition() * food.getSaturationModifier();
    }

    static void eat(ServerLevel level, Item item, int hunger, float modifier) {
        var player = FakePlayerFactory.getMinecraft(level);
        ItemStack stack = new ItemStack(item);
        var food = stack.getFoodProperties(player);
        check(food != null && food.getNutrition() == hunger && food.getSaturationModifier() == modifier
                && !food.canAlwaysEat() && food.getEffects().isEmpty() && stack.getMaxStackSize() == 64
                && stack.getUseDuration() == 32 && stack.getRarity() == Rarity.COMMON
                && !stack.hasCraftingRemainingItem() && !ComposterBlock.COMPOSTABLES.containsKey(item), "properties " + item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.getFoodData().setFoodLevel(20);
        check(!stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "full " + item);
        player.getFoodData().setFoodLevel(20 - hunger);
        player.getFoodData().setSaturation(0);
        check(stack.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "hungry " + item);
        player.stopUsingItem();
        check(stack.finishUsingItem(level, player).isEmpty() && player.getActiveEffects().isEmpty()
                && player.getFoodData().getFoodLevel() == 20
                && Math.abs(player.getFoodData().getSaturationLevel() - Math.min(20, 2 * hunger * modifier)) < 0.0001F
                && !player.getInventory().contains(new ItemStack(Items.STICK))
                && !player.getInventory().contains(new ItemStack(Items.BAMBOO)), "eating " + item);
    }

    private static <T extends AbstractCookingRecipe> void cook(ServerLevel level, Pair pair,
                                                               RecipeType<T> type, int ticks, float xp) {
        cook(level, pair.raw(), pair.grilled(), type, ticks, xp);
    }

    static <T extends AbstractCookingRecipe> void cook(ServerLevel level, Item raw, Item cooked,
                                                         RecipeType<T> type, int ticks, float xp) {
        var input = new ItemStack(raw);
        var recipe = level.getRecipeManager().getRecipeFor(type, new SimpleContainer(input), level).orElseThrow();
        check(recipe.getCookingTime() == ticks && recipe.getExperience() == xp, "parameters " + recipe.getId());
        BlockPos pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var area = new AABB(pos).inflate(2);
        check(level.isEmptyBlock(pos) && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "test area");
        try {
            ItemStack result;
            if (type == RecipeType.CAMPFIRE_COOKING) {
                var state = Blocks.CAMPFIRE.defaultBlockState();
                level.setBlockAndUpdate(pos, state);
                var fire = (CampfireBlockEntity) level.getBlockEntity(pos);
                check(fire.placeFood(null, input, ticks) && input.isEmpty(), "campfire input");
                for (int i = 1; i < ticks; i++) CampfireBlockEntity.cookTick(level, pos, state, fire);
                check(level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "campfire early output");
                CampfireBlockEntity.cookTick(level, pos, state, fire);
                var drops = level.getEntitiesOfClass(ItemEntity.class, area);
                check(drops.size() == 1, "campfire drops " + drops.size());
                result = drops.get(0).getItem().copy();
                drops.get(0).discard();
            } else {
                var block = type == RecipeType.SMELTING ? Blocks.FURNACE : Blocks.SMOKER;
                level.setBlockAndUpdate(pos, block.defaultBlockState());
                var oven = (AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
                oven.setItem(0, input);
                oven.setItem(1, new ItemStack(Items.COAL));
                for (int i = 1; i < ticks; i++) {
                    AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
                }
                check(oven.getItem(2).isEmpty(), "early output " + type);
                AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
                check(oven.getItem(0).isEmpty(), "oven input");
                result = oven.removeItemNoUpdate(2);
            }
            check(result.is(cooked) && result.getCount() == 1, "result " + recipe.getId() + " " + result);
            LogUtils.getLogger().info("COOK {} ticks={} xp={} -> {}", recipe.getId(), ticks, xp, result);
        } finally {
            level.removeBlock(pos, false);
        }
    }

    static void tag(String name, List<String> ids) {
        var key = TagKey.create(Registries.ITEM, ResourceLocation.parse(AD + name));
        var actual = ForgeRegistries.ITEMS.tags().getTag(key).stream().collect(Collectors.toSet());
        check(actual.equals(ids.stream().map(SkewerSmoke::item).collect(Collectors.toSet())), name + " " + actual);
    }

    private static Item item(String id) {
        var key = ResourceLocation.parse(id);
        check(ForgeRegistries.ITEMS.containsKey(key), id);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Skewer test failed: " + message);
    }
}
