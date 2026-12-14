package aquaticdelight.smoke;

import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

final class MechanicsSmoke {
    static void run(ServerLevel world) {
        var failures = new ArrayList<String>();
        var player = FakePlayerFactory.getMinecraft(world);
        var pos = world.getSharedSpawnPos().atY(259);
        int compost = 0, eaten = 0, bowls = 0;
        for (var entry : ModItems.ITEMS.getEntries()) {
            var stack = new ItemStack(entry.get());
            var expected = switch (entry.getId().getPath()) {
                case "scallion", "wasabi", "wild_scallions", "wild_wasabi" -> 0.65F;
                case "chopped_scallions", "wasabi_paste" -> 0.30F;
                default -> -1F;
            };
            float chance = ComposterBlock.getValue(stack);
            if (chance != expected) failures.add(entry.getId() + " compost " + chance);
            if (chance > 0) {
                System.out.println("PORT COMPOST " + entry.getId() + " " + chance);
                compost++;
            }
            var food = stack.getFoodProperties(player);
            if (food == null) continue;
            player.removeAllEffects();
            player.getFoodData().setFoodLevel(0);
            player.getFoodData().setSaturation(0);
            player.getInventory().clearContent();
            boolean bowl = stack.getCraftingRemainingItem().is(Items.BOWL);
            var remainder = stack.finishUsingItem(world, player);
            int returned = (remainder.is(Items.BOWL) ? remainder.getCount() : 0) + player.getInventory().countItem(Items.BOWL);
            if (returned != (bowl ? 1 : 0) || (!bowl && !remainder.isEmpty())) failures.add(entry.getId() + " bowl " + returned);
            if (player.getFoodData().getFoodLevel() != food.nutrition()) failures.add(entry.getId() + " hunger");
            for (var effect : food.effects()) {
                var expectedEffect = effect.effect();
                var actual = player.getEffect(expectedEffect.getEffect());
                if (actual == null || actual.getDuration() != expectedEffect.getDuration()
                        || actual.getAmplifier() != expectedEffect.getAmplifier()) failures.add(entry.getId() + " effect");
            }
            bowls += returned;
            eaten++;
        }
        System.out.println("PORT ate=" + eaten + " bowls=" + bowls + " compostables=" + compost);
        if (eaten != 118 || compost != 6) failures.add("counts");
        for (var crop : List.of(ModBlocks.WASABI.get(), ModBlocks.SCALLIONS.get())) {
            var young = Block.getDrops(crop.getStateForAge(0), world, pos, null);
            var ripe = Block.getDrops(crop.getStateForAge(7), world, pos, null);
            if (young.size() != 1 || young.getFirst().getCount() != 1 || !young.getFirst().is(crop.asItem())
                    || ripe.size() != 1 || !ripe.getFirst().is(crop.asItem()) || ripe.getFirst().getCount() < 2
                    || ripe.getFirst().getCount() > 4) failures.add("harvest " + crop);
            System.out.println("PORT crop=" + crop + " young=" + young + " ripe=" + ripe);
        }
        for (var plant : List.of(ModBlocks.WILD_SCALLIONS.get(), ModBlocks.WILD_WASABI.get())) {
            var plain = Block.getDrops(plant.defaultBlockState(), world, pos, null);
            var shears = Block.getDrops(plant.defaultBlockState(), world, pos, null, player, new ItemStack(Items.SHEARS));
            var ingredient = plant == ModBlocks.WILD_SCALLIONS.get() ? ModItems.SCALLION.get() : ModItems.WASABI.get();
            if (plain.size() != 1 || !plain.getFirst().is(ingredient) || shears.size() != 1
                    || !shears.getFirst().is(plant.asItem())) failures.add("wild " + plant);
            System.out.println("PORT wild=" + plant + " hand=" + plain + " shears=" + shears);
        }
        var features = new HashSet<String>();
        for (var biome : world.registryAccess().registryOrThrow(Registries.BIOME)) {
            for (var step : biome.getGenerationSettings().features()) {
                for (var holder : step) {
                    var id = holder.getRegisteredName();
                    if (id.startsWith("aquatic_delight:")) features.add(id);
                }
            }
        }
        System.out.println("PORT biome features=" + features);
        if (features.size() != 7) failures.add("biome modifiers " + features.size());
        if (!world.isEmptyBlock(pos) || !world.isEmptyBlock(pos.below())) throw new AssertionError("occupied test area");
        var pot = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cooking_pot"));
        world.setBlockAndUpdate(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        world.setBlockAndUpdate(pos, pot.defaultBlockState());
        try {
            var entity = (CookingPotBlockEntity) world.getBlockEntity(pos);
            var recipe = world.getRecipeManager().byKey(ResourceLocation.parse("aquatic_delight:cooking/ramen")).orElseThrow().value();
            var inv = entity.getInventory();
            for (int i = 0; i < 6; i++) inv.setStackInSlot(i, recipe.getIngredients().get(5 - i).getItems()[0].copyWithCount(1));
            inv.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
            int ticks = 0;
            while (ticks < 305 && inv.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT).isEmpty()) {
                CookingPotBlockEntity.cookingTick(world, pos, world.getBlockState(pos), entity);
                ticks++;
            }
            var result = inv.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT);
            System.out.println("PORT pot=" + result + " ticks=" + ticks);
            if (!result.is(ModItems.RAMEN.get()) || result.getCount() != 1 || !inv.getStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT).isEmpty())
                failures.add("ramen");
            entity.clearContent();
        } finally {
            world.removeBlock(pos, false);
            world.removeBlock(pos.below(), false);
        }
        if (!failures.isEmpty()) throw new AssertionError(failures);
        System.out.println("PORT MECHANICS PASS");
    }
}
