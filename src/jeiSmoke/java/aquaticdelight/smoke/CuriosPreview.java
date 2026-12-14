package aquaticdelight.smoke;

import aquaticdelight.basket.BasketEntity;
import aquaticdelight.basket.BasketMenu;
import aquaticdelight.basket.BasketStorage;
import aquaticdelight.basket.Baskets;
import aquaticdelight.basket.client.BasketScreen;
import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;

/** Runs only in the isolated quick-play save. Exercise real network menu open, buttons and invalidation. */
final class CuriosPreview {
    private int stage;
    private int ticks;
    private int page;
    private BlockPos pos;
    private boolean spawned;
    private int wornFrames;
    private CameraType camera;

    boolean waitForSync(Minecraft game) {
        if (stage == 10) return false;
        var server = game.getSingleplayerServer();
        if (server == null || ++ticks > 500) throw new IllegalStateException("Basket preview timeout " + stage);
        var id = game.player.getUUID();
        boolean worn = !Baskets.worn(game.player).isEmpty();
        boolean closed = game.player.containerMenu == game.player.inventoryMenu && game.screen == null;
        var screen = game.screen instanceof BasketScreen gui ? gui : null;
        var menu = screen == null ? null : screen.getMenu();
        if (stage == 0) {
            CuriosSmoke.checkPlayer(game.player);
            Baskets.requestOpen();
            stage = 1;
        } else if (stage == 1 && ticks > 12 && closed) {
            if (CuriosCompat.isLoaded()) {
                server.execute(() -> EquippedSmoke.toggleBasket(server.getPlayerList().getPlayer(id), true));
                stage = 2;
            } else stage = 4;
        } else if (stage == 2 && worn) {
            if (wornFrames++ == 0) {
                camera = game.options.getCameraType();
                game.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            if (wornFrames < 30) return true;
            Screenshot.grab(game.gameDirectory, "basket-equipped.png", game.getMainRenderTarget(), msg -> {});
            game.options.setCameraType(camera);
            KeyMapping.click(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_B));
            stage = 3;
        } else if (stage == 3 && menu != null) {
            if (!spawned) {
                spawned = true;
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    var item = new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX() + 2.5,
                            player.getY() + 0.8, player.getZ(), new ItemStack(net.minecraft.world.item.Items.COD, 4));
                    item.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                    item.setNoGravity(true);
                    player.level().addFreshEntity(item);
                });
            } else if (menu.getSlot(BluefinSmoke.hasSteak() ? 22 : 21).getItem().getCount() == 4) {
                LogUtils.getLogger().info("BASKET LIVE PASS | actual player tick collected 4 cod and updated hidden slot");
                server.execute(() -> EquippedSmoke.toggleBasket(server.getPlayerList().getPlayer(id), false));
                stage = 4;
            }
        } else if (stage == 4 && !worn && closed) {
            if (CuriosCompat.isLoaded()) LogUtils.getLogger().info("BASKET KEY PASS | B opened worn stack, removal closed menu");
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Test hand occupied");
                var stack = new ItemStack(ModItems.FISH_BASKET.get());
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                stack.use(player.level(), player, InteractionHand.MAIN_HAND);
                player.containerMenu.setCarried(new ItemStack(net.minecraft.world.item.Items.COD, 3));
                player.containerMenu.broadcastChanges();
            });
            stage = 5;
        } else if (stage == 5 && menu != null && ticks % 5 == 0) {
            if (menu.pages().size() != 6 || menu.size() != (aquaticdelight.recipe.SnowCrabCompat.available() ? 42 : 41) + (BluefinSmoke.hasSteak() ? 1 : 0) || !menu.collecting()) throw new IllegalStateException("Layout");
            if (page == 0 && menu.getCarried().isEmpty()) return true;
            if (menu.getCarried().getCount() != 3) throw new IllegalStateException("Tab lost cursor");
            if (page == 5 && menu.page() == 4) {
                Screenshot.grab(game.gameDirectory, "tako-misc.png", game.getMainRenderTarget(), msg -> {});
            }
            if (page < 6) {
                int x = screen.getGuiLeft() - 10;
                int y = screen.getGuiTop() + 24 + 24 * page;
                screen.mouseClicked(x, y, 0);
                screen.mouseReleased(x, y, 0);
                if (menu.page() != page++) throw new IllegalStateException("Tab");
            } else {
                int x = screen.getGuiLeft() + 154;
                int y = screen.getGuiTop() + 13;
                screen.mouseClicked(x, y, 0);
                screen.mouseReleased(x, y, 0);
                stage = 6;
            }
        } else if (stage == 6 && menu != null && !menu.collecting() && ticks % 8 == 0) {
            Screenshot.grab(game.gameDirectory, "basket-test.png", game.getMainRenderTarget(), msg -> {});
            pos = game.player.blockPosition().north(2).above();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                if (BasketStorage.enabled(player.getMainHandItem())) throw new IllegalStateException("Toggle");
                if (player.containerMenu.getCarried().getCount() != 3) throw new IllegalStateException("Server cursor");
                player.containerMenu.setCarried(ItemStack.EMPTY);
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            });
            stage = 7;
        } else if (stage == 7 && closed) {
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                var level = player.serverLevel();
                if (!level.isEmptyBlock(pos)) throw new IllegalStateException("Test block occupied");
                var state = ModBlocks.FISH_BASKET.get().defaultBlockState();
                level.setBlockAndUpdate(pos, state);
                state.use(level, player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
            });
            stage = 8;
        } else if (stage == 8 && menu != null) {
            server.execute(() -> server.overworld().removeBlock(pos, false));
            stage = 9;
        } else if (stage == 9 && closed) {
            LogUtils.getLogger().info("BASKET CLIENT PASS | unauthorized request, hand, six tabs with cursor, toggle, block, stale closure");
            stage = 10;
        }
        return stage != 10;
    }
}
