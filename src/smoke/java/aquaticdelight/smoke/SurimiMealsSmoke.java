package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import static aquaticdelight.smoke.FinaleSpec.*;

/** Pass real outputs between stations, including the partially used dried bonito. */
final class SurimiMealsSmoke {
    static void run(ServerLevel level, ServerPlayer player) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 24);
        var area = new AABB(pos).inflate(3);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "surimi site");
        level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
        try {
            var cooked = heat(level, pos, Blocks.FURNACE, new ItemStack(resolve("ae:raw_skipjack_tuna")),
                    200, "ae:cooked_skipjack_tuna");
            var dried = heat(level, pos, Blocks.SMOKER, cooked, 400, "dried_bonito");
            check(dried.getMaxDamage() == 32 && !dried.isDamaged(), "fresh bonito");

            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            var mallet = new ItemStack(ModItems.MEAT_MALLET.get());
            var knife = new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get());
            var paste = ItemStack.EMPTY;
            for (int i = 0; i < 3; i++) {
                var batch = cut(level, board, player, mallet, new ItemStack(Items.COD), "fish_paste", 2);
                if (paste.isEmpty()) paste = batch;
                else paste.grow(batch.getCount());
            }
            var balls = new ItemStack[3];
            for (int i = 0; i < balls.length; i++) {
                balls[i] = cut(level, board, player, mallet, paste.split(1), "fish_ball", 1);
            }
            var pasta = cut(level, board, player, knife, new ItemStack(resolve("fd:wheat_dough")), "fd:raw_pasta", 1);
            var garnish = cut(level, board, player, knife, new ItemStack(resolve("scallion")), "chopped_scallions", 2);
            var flakes = cut(level, board, player, knife, dried, "bonito_flakes", 1);
            check(board.getStoredItem().is(resolve("dried_bonito")) && board.getStoredItem().getDamageValue() == 1,
                    "bonito remaining");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            board.getBlockState().use(level, player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
            check(board.isEmpty(), "retrieve bonito");
            level.setBlockAndUpdate(pos, ModBlocks.COOKING_POT.get().defaultBlockState());
            var pot = (CookingPotBlockEntity) level.getBlockEntity(pos);
            var curry = cook(level, pot, "curry_fish_balls", 200, 1, balls[0], new ItemStack(Items.POTATO),
                    balls[1], new ItemStack(resolve("fd:onion")), balls[2]);
            var bowl = curry.finishUsingItem(level, player);
            check(bowl.is(Items.BOWL) && bowl.getCount() == 1, "curry bowl");
            var naruto = cook(level, pot, "narutomaki", 200, 4, paste.split(1), new ItemStack(Items.BEETROOT), paste.split(1));
            var ramen = cook(level, pot, "ramen", 300, 1, flakes, new ItemStack(Items.EGG), garnish.split(1),
                    new ItemStack(Items.DRIED_KELP), pasta, naruto.split(1));
            bowl = ramen.finishUsingItem(level, player);
            check(bowl.is(Items.BOWL) && bowl.getCount() == 1 && naruto.getCount() == 3
                    && paste.getCount() == 1 && garnish.getCount() == 1, "ramen bowl and leftovers");
            LogUtils.getLogger().info("SURIMI PASS | cod -> paste -> 3 balls -> curry; paste -> narutomaki, "
                    + "skipjack -> cooked -> dried -> flakes, dough -> pasta, scallion -> garnish -> ramen");
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static ItemStack heat(ServerLevel level, BlockPos pos, Block block, ItemStack input, int ticks, String id) {
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        var oven = (AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
        oven.setItem(0, input);
        oven.setItem(1, new ItemStack(Items.COAL));
        for (int i = 0; i < ticks; i++) {
            AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
        }
        var out = oven.removeItemNoUpdate(2);
        check(oven.isEmpty() && out.is(resolve(id)) && out.getCount() == 1, "heat " + id);
        return out;
    }

    private static ItemStack cut(ServerLevel level, CuttingBoardBlockEntity board, ServerPlayer player,
                                 ItemStack tool, ItemStack input, String id, int count) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        board.addItem(input);
        check(board.processStoredItemUsingTool(tool, player), "cut " + id);
        var result = ItemStack.EMPTY;
        for (var drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(board.getBlockPos()).inflate(3))) {
            var stack = drop.getItem();
            if (stack.is(resolve(id)) && result.isEmpty()) result = stack.split(stack.getCount());
            else check(stack.is(Items.BONE_MEAL) && id.equals("fish_paste"), "unexpected drop " + stack);
            drop.discard();
        }
        check(result.getCount() == count, "cut result " + id);
        return result;
    }

    private static ItemStack cook(ServerLevel level, CookingPotBlockEntity pot, String id, int ticks, int count,
                                  ItemStack... inputs) {
        var inv = pot.getInventory();
        for (int i = 0; i < inputs.length; i++) inv.setStackInSlot(i, inputs[i]);
        if (count == 1) inv.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
        FinaleSmoke.tick(level, pot, ticks);
        var out = inv.extractItem(CookingPotBlockEntity.OUTPUT_SLOT, 64, false);
        check(out.is(resolve(id)) && out.getCount() == count, "serve " + id);
        for (int i = 0; i < inv.getSlots(); i++) check(inv.getStackInSlot(i).isEmpty(), "unused input " + id);
        return out;
    }
}
