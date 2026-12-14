package aquaticdelight.smoke;

import aquaticdelight.basket.BasketStorage;
import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static aquaticdelight.smoke.FinaleSpec.*;

final class FinaleSmoke {
    static void run(ServerLevel level) {
        String section = System.getenv().getOrDefault("FINALE_SECTION", "all");
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "FinaleQA"));
        player.setPos(level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 32).getCenter());
        if (section.equals("all") || section.equals("food") || supplementOnly()) foods(level);
        if (section.equals("all") || section.equals("craft")) crafts(level, player);
        if (section.equals("all") || section.equals("heat")) heatAndBoard(level);
        if (section.equals("all") || section.equals("pots") || supplementOnly()) pots(level);
        if (section.equals("all") || section.equals("overflow")) overflow(level, player);
        if (section.equals("all") || section.equals("chain")) chain(level, player);
        if (section.equals("all") || section.equals("surimi") || supplementOnly()) SurimiMealsSmoke.run(level, player);
        LogUtils.getLogger().info("FINALE SERVER PASS | {}", section);
    }

    private static void foods(ServerLevel level) {
        var basket = new BasketStorage(new ItemStack(ModItems.FISH_BASKET.get()), () -> {});
        check(basket.getContainerSize() == 43 && FOODS.size() == 32, "counts");
        if (supplementOnly()) check(selectedFoods().size() == 2 && selectedDishes().size() == 2, "supplement");
        for (var food : selectedFoods()) {
            var stack = new ItemStack(food.item());
            check(!basket.canAddItem(stack) && basket.insert(stack) == 0, "basket " + food.name());
            for (String tag : List.of("raw_fish_meat", "raw_fish_slices", "raw_fish_cuts", "raw_fish_pastes", "raw_fish_balls")) {
                check(!stack.is(TagKey.create(Registries.ITEM, key(tag))), "tag " + tag + food.name());
            }
            if (food.bowl()) {
                var effects = new HashMap<MobEffect, Integer>();
                if (food.comfort() > 0) effects.put(ModEffects.COMFORT.get(), food.comfort());
                if (food.nourishment() > 0) effects.put(ModEffects.NOURISHMENT.get(), food.nourishment());
                MealSmoke.eatStack(level, new ItemStack(food.item(), 2), food.hunger(), food.saturation(), effects);
            } else SkewerSmoke.eat(level, food.item(), food.hunger(), food.saturation());
        }
        LogUtils.getLogger().info("FINALE FOOD PASS | {} foods, effects, bowls, basket and tags", selectedFoods().size());
    }

    private static List<List<Item>> variants(Dish dish) {
        List<List<Item>> combinations = List.of(List.of());
        for (var slot : dish.slots()) {
            var next = new ArrayList<List<Item>>();
            for (var prefix : combinations) for (var item : slot) {
                var row = new ArrayList<>(prefix);
                row.add(item);
                next.add(row);
            }
            combinations = next;
        }
        return combinations;
    }

    private static void crafts(ServerLevel level, ServerPlayer player) {
        var inv = player.getInventory();
        var manager = level.getRecipeManager();
        for (var dish : DISHES) {
            if (dish.pot()) continue;
            boolean roll = dish.name().equals("bluefin_tuna_sushi_roll");
            var choices = dish.slots();
            var recipe = manager.byKey(dish.id()).orElseThrow();
            check(roll ? recipe instanceof ShapedRecipe : recipe instanceof ShapelessRecipe, "type " + dish.name());
            var inputs = variants(dish);
            for (int size = choices.size() <= 4 ? 2 : 3; size <= 3; size++) {
                var grid = new TransientCraftingContainer(player.inventoryMenu, size, size);
                for (var items : inputs) {
                    for (int i = 0; i < items.size(); i++) grid.setItem(i, new ItemStack(items.get(i)));
                    var match = manager.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
                    var result = match.assemble(grid, level.registryAccess());
                    check(match.getId().equals(dish.id()) && result.is(dish.output()) && result.getCount() == dish.count(), dish.name());
                    var left = match.getRemainingItems(grid);
                    for (int i = 0; i < left.size(); i++) {
                        check(grid.getItem(i).is(resolve("fd:cooked_rice"))
                                ? left.get(i).is(Items.BOWL) && left.get(i).getCount() == 1 : left.get(i).isEmpty(), "remaining " + dish.name());
                    }
                }
                if (size == 3) {
                    var match = manager.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
                    for (int i = 0; i < choices.size(); i++) {
                        var saved = grid.getItem(i);
                        for (Item item : ForgeRegistries.ITEMS.getValues()) {
                            grid.setItem(i, new ItemStack(item));
                            check(match.matches(grid, level) == choices.get(i).contains(item), dish.name() + " slot " + i + " " + item);
                        }
                        grid.setItem(i, saved);
                    }
                }
            }
            inv.clearContent();
            var menu = new CraftingMenu(8, inv, ContainerLevelAccess.create(level, player.blockPosition()));
            for (int i = 0; i < choices.size(); i++) menu.getSlot(1 + i).set(new ItemStack(inputs.get(0).get(i), 4));
            check(menu.getSlot(0).getItem().is(dish.output()), "preview " + dish.name());
            menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            int bowls = inv.countItem(Items.BOWL);
            for (int i = 1; i <= 9; i++) {
                var stack = menu.getSlot(i).getItem();
                check(stack.isEmpty() || stack.is(Items.BOWL), "leftover " + dish.name());
                bowls += stack.getCount();
            }
            check(inv.countItem(dish.output()) == dish.count() * 4 && bowls == (roll ? 8 : dish.name().endsWith("_gunkan") ? 4 : 0),
                    "shift " + dish.name());
            LogUtils.getLogger().info("FINALE CRAFT {} combinations={} shift bowls={}", dish.name(), inputs.size(), bowls);
        }
        inv.clearContent();
        LogUtils.getLogger().info("FINALE CRAFT PASS | 10 recipes, all substitutions and shift");
    }

    private static void heatAndBoard(ServerLevel level) {
        for (var name : List.of("chikuwa", "hairtail_skewer", "barracuda_skewer")) {
            var raw = resolve("raw_" + name);
            boolean bamboo = name.equals("chikuwa");
            var cooked = resolve(bamboo ? name : "grilled_" + name);
            SkewerSmoke.cook(level, raw, cooked, RecipeType.SMELTING, 200, bamboo ? 0.2F : 0.35F);
            SkewerSmoke.cook(level, raw, cooked, RecipeType.SMOKING, 100, bamboo ? 0.2F : 0.35F);
            SkewerSmoke.cook(level, raw, cooked, RecipeType.CAMPFIRE_COOKING, 600, 0);
        }
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 18);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()), "board site");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            var roll = resolve("bluefin_tuna_sushi_roll");
            for (var knife : List.of(resolve("fd:iron_knife"), ModItems.SEA_PLATINUM_KNIFE.get())) {
                MalletSmoke.process(level, board, new ItemStack(knife), roll, resolve("bluefin_tuna_maki"), 3, 0);
            }
            MalletSmoke.reject(level, board, roll, new ItemStack(ModItems.MEAT_MALLET.get()));
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
        LogUtils.getLogger().info("FINALE HEAT PASS | 9 cooks and roll tools");
    }

    private static void pots(ServerLevel level) {
        var recipes = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get());
        for (var dish : selectedDishes()) {
            if (!dish.pot()) continue;
            var recipe = (CookingPotRecipe) level.getRecipeManager().byKey(dish.id()).orElseThrow();
            var meal = recipe.getResultItem(level.registryAccess());
            check(recipe.getCookTime() == dish.ticks() && recipe.getExperience() == dish.xp() && meal.is(dish.output())
                    && meal.getCount() == dish.count() && recipe.getOutputContainer().isEmpty() == (dish.count() > 1),
                    "pot parameters " + dish.name());
            var choices = dish.slots();
            var inputs = variants(dish);
            for (var items : inputs) {
                MealSmoke.matches(level, recipes, dish.output(), items.toArray(Item[]::new));
            }
            for (int i = 0; i < choices.size(); i++) {
                var variant = inputs.get(0).toArray(Item[]::new);
                for (Item item : ForgeRegistries.ITEMS.getValues()) {
                    variant[i] = item;
                    MealSmoke.matches(level, List.of(recipe), choices.get(i).contains(item) ? dish.output() : null, variant);
                }
            }
            if (dish.name().equals("fish_tofu")) {
                MealSmoke.matches(level, List.of(recipe), null, resolve("fish_paste"), Items.EGG, resolve("fd:wheat_dough"));
            }
            cook(level, dish, inputs.get(0), inputs.get(inputs.size() - 1));
            LogUtils.getLogger().info("FINALE POT {} x{} combinations={} ticks={} xp={}", dish.name(), dish.count(),
                    inputs.size(), dish.ticks(), dish.xp());
        }
        LogUtils.getLogger().info("FINALE POTS PASS | selected dishes, two cycles, automation, container checks");
    }

    static void tick(ServerLevel level, CookingPotBlockEntity pot, int ticks) {
        for (int i = 0; i < ticks; i++) CookingPotBlockEntity.cookingTick(level, pot.getBlockPos(), pot.getBlockState(), pot);
    }

    private static void cook(ServerLevel level, Dish dish, List<Item> first, List<Item> second) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 16);
        var area = new AABB(pos).inflate(3);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()) && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "site");
        level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(pos, ModBlocks.COOKING_POT.get().defaultBlockState());
        var pot = (CookingPotBlockEntity) level.getBlockEntity(pos);
        var inv = pot.getInventory();
        var top = pot.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).resolve().orElseThrow();
        var side = pot.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).resolve().orElseThrow();
        int container = CookingPotBlockEntity.CONTAINER_SLOT;
        int output = CookingPotBlockEntity.OUTPUT_SLOT;
        boolean bowl = dish.count() == 1;
        try {
            for (int batch = 0; batch < 2; batch++) {
                var inputs = new ArrayList<>(batch == 0 ? first : second);
                var milk = inputs.indexOf(resolve("fd:milk_bottle"));
                if (milk < 0) milk = inputs.indexOf(Items.MILK_BUCKET);
                if (milk >= 0) inputs.set(milk, batch == 0 ? Items.MILK_BUCKET : resolve("fd:milk_bottle"));
                for (int i = 0; i < inputs.size(); i++) {
                    check(top.insertItem(i, new ItemStack(inputs.get(i)), false).isEmpty(), "input " + dish.name());
                }
                if (batch == 1) check(side.insertItem(container, new ItemStack(Items.BOWL), false).isEmpty(), "bowl input");
                tick(level, pot, dish.ticks() - 1);
                check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).getCount() == batch * dish.count(), "early " + dish.name());
                tick(level, pot, 1);
                for (int i = 0; i < 6; i++) check(inv.getStackInSlot(i).isEmpty(), "ingredient " + dish.name());
                var drops = level.getEntitiesOfClass(ItemEntity.class, area);
                var remainder = milk >= 0 ? (batch == 0 ? Items.BUCKET : Items.GLASS_BOTTLE)
                        : dish.name().equals("oden") ? Items.BOWL : Items.AIR;
                check(drops.size() == (remainder == Items.AIR ? 0 : 1), "dropped containers " + dish.name() + drops);
                for (var drop : drops) {
                    check(drop.getItem().is(remainder) && drop.getItem().getCount() == 1, "return " + dish.name());
                    LogUtils.getLogger().info("FINALE RETURN {} -> {}", dish.name(), drop.getItem());
                    drop.discard();
                }
                if (batch == 0 && bowl) {
                    check(pot.getMeal().is(dish.output()) && inv.getStackInSlot(output).isEmpty(), "requires bowl " + dish.name());
                    check(side.insertItem(container, new ItemStack(Items.BOWL), false).isEmpty(), "bowl");
                    tick(level, pot, 1);
                }
                check(pot.getMeal().isEmpty() && inv.getStackInSlot(output).is(dish.output())
                        && inv.getStackInSlot(output).getCount() == (batch + 1) * dish.count(), "output " + dish.name());
            }
            if (!bowl) check(inv.extractItem(container, 64, false).is(Items.BOWL), "bowl untouched");
            var served = side.extractItem(output, 64, false);
            check(served.is(dish.output()) && served.getCount() == 2 * dish.count(), "automatic extraction");
            for (int i = 0; i < inv.getSlots(); i++) check(inv.getStackInSlot(i).isEmpty(), "extra stack " + dish.name());
        } finally {
            pot.clearContent();
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    // Feed actual intermediate stacks into the next station; no test-only foods.
    private static void chain(ServerLevel level, ServerPlayer player) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 20);
        var area = new AABB(pos).inflate(3);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "chain site");
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        try {
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            var mallet = new ItemStack(ModItems.MEAT_MALLET.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, mallet);
            var paste = new ArrayList<ItemStack>();
            for (int i = 0; i < 2; i++) {
                board.addItem(new ItemStack(Items.COD));
                check(board.processStoredItemUsingTool(mallet, player), "cod");
                for (var drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
                    var stack = drop.getItem();
                    if (stack.is(ModItems.FISH_PASTE.get())) {
                        while (!stack.isEmpty()) paste.add(stack.split(1));
                    } else check(stack.is(Items.BONE_MEAL), "cod byproduct");
                    drop.discard();
                }
            }
            check(paste.size() == 4, "paste supply");
            board.addItem(paste.get(0));
            check(board.processStoredItemUsingTool(mallet, player), "ball");
            var entity = level.getEntitiesOfClass(ItemEntity.class, area).get(0);
            var ball = entity.getItem().split(1);
            entity.discard();
            var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
            grid.setItem(1, paste.get(1));
            grid.setItem(3, new ItemStack(Items.BAMBOO));
            var raw = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow()
                    .assemble(grid, level.registryAccess());
            new net.minecraft.world.inventory.ResultSlot(player, grid, new net.minecraft.world.inventory.ResultContainer(),
                    0, 0, 0).onTake(player, raw);
            check(grid.isEmpty() && !player.getInventory().contains(new ItemStack(Items.BAMBOO)), "bamboo consumed");
            level.setBlockAndUpdate(pos, Blocks.SMOKER.defaultBlockState());
            var smoker = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
            smoker.setItem(0, raw);
            smoker.setItem(1, new ItemStack(Items.COAL));
            for (int i = 0; i < 100; i++) {
                net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), smoker);
            }
            var chikuwa = smoker.removeItemNoUpdate(2);
            level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.COOKING_POT.get().defaultBlockState());
            var pot = (CookingPotBlockEntity) level.getBlockEntity(pos);
            var inv = pot.getInventory();
            inv.setStackInSlot(0, paste.get(2));
            inv.setStackInSlot(1, new ItemStack(Items.EGG));
            tick(level, pot, 200);
            var tofu = inv.extractItem(8, 64, false);
            inv.setStackInSlot(0, paste.get(3));
            inv.setStackInSlot(1, new ItemStack(Items.CARROT));
            inv.setStackInSlot(2, new ItemStack(ModItems.CHOPPED_SCALLIONS.get()));
            tick(level, pot, 200);
            var cakes = inv.extractItem(8, 64, false);
            inv.setStackInSlot(0, new ItemStack(Items.DRIED_KELP));
            inv.setStackInSlot(1, new ItemStack(ModItems.BONITO_FLAKES.get()));
            inv.setStackInSlot(7, new ItemStack(Items.BOWL));
            tick(level, pot, 100);
            var stock = inv.extractItem(8, 1, false);
            var ingredients = List.of(stock, ball, chikuwa, cakes.split(1), tofu.split(1), new ItemStack(Items.EGG));
            for (int i = 0; i < ingredients.size(); i++) inv.setStackInSlot(i, ingredients.get(i));
            tick(level, pot, 300);
            var drops = level.getEntitiesOfClass(ItemEntity.class, area);
            check(drops.size() == 1 && drops.get(0).getItem().is(Items.BOWL), "stock bowl");
            inv.setStackInSlot(7, drops.get(0).getItem().split(1));
            drops.get(0).discard();
            tick(level, pot, 1);
            var oden = inv.extractItem(8, 64, false);
            check(oden.is(ModItems.ODEN.get()) && oden.getCount() == 1 && tofu.getCount() == 1 && cakes.getCount() == 1, "oden");
            check(oden.finishUsingItem(level, player).is(Items.BOWL), "chain bowl");
            LogUtils.getLogger().info("FINALE CHAIN PASS | two cod -> 4 paste -> ball, chikuwa, tofu, satsuma -> oden, one bowl");
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static void overflow(ServerLevel level, ServerPlayer player) {
        var pos = player.blockPosition();
        var area = new AABB(pos).inflate(3);
        var inv = player.getInventory();
        for (int i = 0; i < 36; i++) inv.setItem(i, new ItemStack(Items.STONE, 64));
        var food = new ItemStack(ModItems.TUNA_SALAD.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, food);
        player.getFoodData().setFoodLevel(1);
        var eaten = food.finishUsingItem(level, player);
        var bowls = level.getEntitiesOfClass(ItemEntity.class, area);
        check(eaten.getCount() == 1 && inv.countItem(Items.BOWL) == 0 && bowls.size() == 1
                && bowls.get(0).getItem().is(Items.BOWL) && bowls.get(0).getItem().getCount() == 1, "full player inventory " + bowls);
        bowls.get(0).discard();
        inv.clearContent();
        var site = pos.east(4);
        check(level.isEmptyBlock(site) && level.isEmptyBlock(site.below()), "pot site");
        level.setBlockAndUpdate(site.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(site, ModBlocks.COOKING_POT.get().defaultBlockState());
        var pot = (CookingPotBlockEntity) level.getBlockEntity(site);
        var slots = pot.getInventory();
        int output = CookingPotBlockEntity.OUTPUT_SLOT;
        int container = CookingPotBlockEntity.CONTAINER_SLOT;
        try {
            slots.setStackInSlot(output, new ItemStack(ModItems.ODEN.get(), 16));
            slots.setStackInSlot(container, new ItemStack(Items.BOWL, 2));
            var oden = DISHES.stream().filter(d -> d.name().equals("oden")).findFirst().orElseThrow();
            var inputs = variants(oden).get(0);
            for (int i = 0; i < inputs.size(); i++) slots.setStackInSlot(i, new ItemStack(inputs.get(i)));
            tick(level, pot, 310);
            check(slots.getStackInSlot(output).getCount() == 16 && slots.getStackInSlot(container).getCount() == 2
                    && pot.getMeal().getCount() == 1, "blocked output");
            var returned = level.getEntitiesOfClass(ItemEntity.class, new AABB(site).inflate(3));
            check(returned.size() == 1 && returned.get(0).getItem().is(Items.BOWL), "stock bowl");
            returned.get(0).discard();
            var other = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "OdenQA"));
            other.setPos(site.getCenter());
            player.setPos(site.getCenter());
            var first = pot.createMenu(4, inv, player);
            var second = pot.createMenu(5, other.getInventory(), other);
            first.clicked(output, 0, ClickType.QUICK_MOVE, player);
            second.clicked(output, 0, ClickType.QUICK_MOVE, other);
            check(inv.countItem(ModItems.ODEN.get()) + other.getInventory().countItem(ModItems.ODEN.get()) == 16, "shared output");
            tick(level, pot, 2);
            check(slots.getStackInSlot(output).getCount() == 1 && slots.getStackInSlot(container).getCount() == 1
                    && pot.getMeal().isEmpty(), "release blocked meal");
        } finally {
            pot.clearContent();
            level.removeBlock(site, false);
            level.removeBlock(site.below(), false);
        }
        LogUtils.getLogger().info("FINALE OVERFLOW PASS | full inventory, blocked output, two server players");
    }
}
