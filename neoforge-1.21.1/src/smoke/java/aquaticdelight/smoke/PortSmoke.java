package aquaticdelight.smoke;

import aquaticdelight.basket.*;
import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import java.util.*;

@EventBusSubscriber(modid = "aquatic_delight")
public final class PortSmoke {
    private static final List<String> failures = new ArrayList<>();

    private static void check(boolean ok, String detail) {
        if (!ok) failures.add(detail);
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        var server = event.getServer();
        if (!server.isDedicatedServer() || System.getProperty("aquaticdelight.curios") == null) return;
        var world = server.overworld();
        try {
            if (Boolean.getBoolean("aquaticdelight.mechanicsOnly")) {
                MechanicsSmoke.run(world);
                return;
            }
            if (Boolean.getBoolean("aquaticdelight.curios")) {
                scan(world);
                if (!Boolean.getBoolean("aquaticdelight.recipesOnly")) {
                    board(world);
                    basket(world);
                }
                processing(world);
            }
            var player = FakePlayerFactory.getMinecraft(world);
            int slots = CuriosCompat.slotCount(player, "back");
            System.out.println("PORT back=" + slots + " curios=" + CuriosCompat.isLoaded());
            check(CuriosCompat.isLoaded() == Boolean.getBoolean("aquaticdelight.curios"), "Curios environment");
            check(slots == (CuriosCompat.isLoaded() ? 1 : 0) && Baskets.worn(player).isEmpty(), "back");
            if (!failures.isEmpty()) throw new AssertionError(failures);
            System.out.println("PORT SERVER PASS");
        } finally {
            server.halt(false);
        }
    }

    private static void scan(ServerLevel world) {
        if (!Boolean.getBoolean("aquaticdelight.recipesOnly")) items();
        recipes(world);
    }

    private static void items() {
        int foodCount = 0;
        for (var entry : ModItems.ITEMS.getEntries()) {
            var stack = new ItemStack(entry.get());
            var food = stack.getFoodProperties(null);
            List<String> effects = new ArrayList<>();
            if (food != null) {
                foodCount++;
                for (var e : food.effects()) {
                    var effect = e.effect();
                    effects.add(effect.getEffect().getRegisteredName() + "@" + (effect.getAmplifier() + 1)
                            + "/" + effect.getDuration() + "/" + e.probability());
                }
            }
            Collections.sort(effects);
            System.out.println("PORT ITEM " + entry.getId() + " " + stack.getMaxStackSize() + " "
                    + stack.getMaxDamage() + " " + (food == null ? "-" : food.nutrition() + " "
                    + food.saturation() + " " + food.eatDurationTicks() + " "
                    + (effects.isEmpty() ? "-" : String.join(";", effects))));
        }
        check(ModItems.ITEMS.getEntries().size() == 127 && foodCount == 118, "food=" + foodCount);
    }

    private static void recipes(ServerLevel world) {
        int count = 0, cuts = 0, pots = 0, overrides = 0;
        for (var holder : world.getRecipeManager().getRecipes()) {
            var id = holder.id();
            if (id.getNamespace().equals("aquatic_delight")) count++;
            else if (id.toString().matches("farmersdelight:cooked_(cod|salmon)_slice(_from_(campfire_cooking|smoking))?")) overrides++;
            else continue;
            var recipe = holder.value();
            var out = recipe.getResultItem(world.registryAccess());
            System.out.println("PORT RECIPE " + id + " " + out);
            var inputs = new ItemStackHandler(6);
            int slot = 0;
            for (var ingredient : recipe.getIngredients()) {
                if (ingredient.isEmpty()) continue;
                if (ingredient.getItems().length == 0 || ingredient.getItems()[0].isEmpty()
                        || ingredient.getItems()[0].is(Items.BARRIER)) {
                    check(false, "empty ingredient " + id);
                } else if (recipe instanceof CookingPotRecipe) {
                    inputs.setStackInSlot(slot++, ingredient.getItems()[0].copyWithCount(1));
                }
            }
            if (recipe instanceof CookingPotRecipe pot) {
                pots++;
                if (pot.getIngredients().stream().anyMatch(i -> i.getItems().length > 1)) {
                    for (int i = 0; i < pot.getIngredients().size(); i++) {
                        var choices = pot.getIngredients().get(i).getItems();
                        if (choices.length > 1) {
                            inputs.setStackInSlot(i, choices[choices.length - 1].copyWithCount(1));
                            check(pot.matches(new RecipeWrapper(inputs), world), "alternate " + id);
                        }
                    }
                }
                var wrapper = new RecipeWrapper(inputs);
                check(pot.matches(wrapper, world) && ItemStack.matches(pot.assemble(wrapper, world.registryAccess()), out), "pot " + id);
            }
            if (recipe instanceof CuttingBoardRecipe) cuts++;
        }
        System.out.println("PORT recipes=" + count + " cuts=" + cuts + " pots=" + pots + " overrides=" + overrides);
        check(count == 202 && cuts == 54 && pots == 35 && overrides == 6, "recipe count");
    }

    private static void basket(ServerLevel world) {
        var stack = new ItemStack(ModItems.FISH_BASKET.get());
        var storage = new BasketStorage(stack, () -> {});
        System.out.println("PORT cells=" + storage.getContainerSize());
        check(storage.insert(new ItemStack(Items.COD, 37)) == 37, "cod");
        check(storage.insert(new ItemStack(ModItems.RAMEN.get())) == 0, "meal");
        var copy = ItemStack.parseOptional(world.registryAccess(), (net.minecraft.nbt.CompoundTag) stack.save(world.registryAccess()));
        var loaded = new BasketStorage(copy, () -> {});
        check(loaded.countItem(Items.COD) == 37 && loaded.insert(new ItemStack(Items.COD, 39)) == 27, "basket restore");
        check(new BasketStorage(stack, () -> {}).countItem(Items.COD) == 37, "snapshot isolation");
    }

    private static void processing(ServerLevel world) {
        var pos = world.getSharedSpawnPos().atY(258);
        var player = FakePlayerFactory.getMinecraft(world);
        player.setPos(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cutting_board"));
        world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(pos, block.defaultBlockState());
        var mallet = new ItemStack(ModItems.MEAT_MALLET.get());
        try {
            var board = (CuttingBoardBlockEntity) world.getBlockEntity(pos);
            board.addItem(new ItemStack(Items.COD));
            check(board.processStoredItemUsingTool(mallet, player) && board.isEmpty(), "mallet cod");
            int paste = 0, bone = 0;
            for (var drop : world.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4))) {
                if (drop.getItem().is(BuiltInRegistries.ITEM.get(ResourceLocation.parse("aquatic_delight:fish_paste")))) paste += drop.getItem().getCount();
                if (drop.getItem().is(Items.BONE_MEAL)) bone += drop.getItem().getCount();
                drop.discard();
            }
            check(paste == 2 && bone == 1 && mallet.getDamageValue() == 1, "cod yield");
            System.out.println("PORT mallet paste=" + paste + " bone=" + bone + " damage=" + mallet.getDamageValue());
            world.setBlockAndUpdate(pos, ModBlocks.FISH_BASKET.get().defaultBlockState());
            var placed = (BasketEntity) world.getBlockEntity(pos);
            placed.storage().insert(new ItemStack(Items.SALMON, 29));
            var copy = new BasketEntity(pos, placed.getBlockState());
            copy.loadWithComponents(placed.saveWithoutMetadata(world.registryAccess()), world.registryAccess());
            check(new BasketStorage(copy.asItem(), () -> {}).countItem(Items.SALMON) == 29, "block storage");
            var slot = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).orElseThrow()
                    .getStacksHandler("back").orElseThrow().getStacks();
            slot.setStackInSlot(0, copy.asItem());
            var fish = new ItemEntity(world, player.getX() + 1, player.getY() + 0.5, player.getZ(), new ItemStack(Items.SALMON, 39));
            fish.setNoPickUpDelay();
            world.addFreshEntity(fish);
            BasketPickup.collect(player);
            var worn = Baskets.worn(player);
            int count = new BasketStorage(worn, () -> {}).countItem(Items.SALMON);
            System.out.println("PORT worn=" + count + " remainder=" + fish.getItem().getCount());
            check(count == 64 && fish.getItem().getCount() == 4, "worn pickup");
            fish.discard();
            slot.setStackInSlot(0, ItemStack.EMPTY);
        } finally {
            world.removeBlock(pos, false);
            world.removeBlock(pos.below(), false);
        }
    }

    private static void board(ServerLevel world) {
        var pos = world.getSharedSpawnPos().atY(256);
        var player = FakePlayerFactory.getMinecraft(world);
        player.setPos(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
        var knife = new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get());
        var mallet = new ItemStack(ModItems.MEAT_MALLET.get());
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cutting_board"));
        world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(pos, block.defaultBlockState());
        try {
            var board = (CuttingBoardBlockEntity) world.getBlockEntity(pos);
            board.addItem(new ItemStack(ModItems.DRIED_BONITO.get()));
            check(!board.processStoredItemUsingTool(mallet, player) && mallet.getDamageValue() == 0, "mallet");
            for (int i = 1; i <= 32; i++) {
                check(board.processStoredItemUsingTool(knife, player), "slice " + i);
                check(i == 32 ? board.isEmpty() : board.getStoredItem().getDamageValue() == i, "damage " + i);
            }
            int flakes = 0;
            for (var entity : world.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4))) {
                if (entity.getItem().is(ModItems.BONITO_FLAKES.get())) {
                    flakes += entity.getItem().getCount();
                    entity.discard();
                }
            }
            System.out.println("PORT flakes=" + flakes + " damage=" + knife.getDamageValue());
            check(flakes == 32 && knife.getDamageValue() == 32, "board");
        } finally {
            world.removeBlock(pos, false);
            world.removeBlock(pos.below(), false);
        }
    }
}
