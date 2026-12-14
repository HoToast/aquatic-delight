package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;

/** Only used in the isolated JEI Board save. Wait for real block entity updates before capture. */
final class BonitoPreview {
    private BlockPos pos;
    private int ticks;
    private int stage;

    boolean waitForBoard(Minecraft game) {
        if (stage == 3) return false;
        var server = game.getSingleplayerServer();
        if (server == null || ++ticks > 300) throw new IllegalStateException("Bonito sync timeout " + stage);
        var level = server.overworld();
        if (pos == null) {
            pos = game.player.blockPosition().south(2).above();
            server.execute(() -> {
                if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.below())) {
                    throw new IllegalStateException("Board preview requires air");
                }
                level.setBlockAndUpdate(pos.below(), Blocks.OAK_PLANKS.defaultBlockState());
                level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
                var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
                var fish = new ItemStack(ModItems.DRIED_BONITO.get());
                fish.setDamageValue(11);
                board.addItem(fish);
            });
        }
        var delta = pos.getCenter().add(0, -0.35, 0).subtract(game.player.getEyePosition());
        game.player.setYRot((float) Math.toDegrees(Math.atan2(-delta.x, delta.z)));
        game.player.setXRot((float) Math.toDegrees(Math.atan2(-delta.y, delta.horizontalDistance())));
        if (!(game.level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity board)) return true;
        var stack = board.getStoredItem();
        if (!stack.is(ModItems.DRIED_BONITO.get())) return true;
        if (stage == 0 && stack.getDamageValue() == 11) {
            stage = 1;
            server.execute(() -> {
                var actual = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
                actual.processStoredItemUsingTool(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()), null);
            });
        } else if (stage == 1 && stack.getDamageValue() == 12) {
            LogUtils.getLogger().info("BONITO SYNC PASS | client received damage 11 -> 12");
            stage = 2;
            ticks = 0;
        } else if (stage == 2 && ticks > 24) {
            Screenshot.grab(game.gameDirectory, "bonito-board.png", game.getMainRenderTarget(),
                    message -> LogUtils.getLogger().info("Board preview {}", message.getString()));
            server.execute(() -> {
                var actual = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
                actual.removeItem();
                level.removeBlock(pos, false);
                level.removeBlock(pos.below(), false);
                level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2),
                        entity -> entity.getItem().is(ModItems.BONITO_FLAKES.get())).forEach(ItemEntity::discard);
            });
            stage = 3;
        }
        return true;
    }
}
