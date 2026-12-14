package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import aquaticdelight.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Client-only display checks in the isolated Board world. No item or entity is sent to the server. */
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class KnifePreview {
    private static boolean compare;
    private int ticks;
    private CameraType camera;
    private ItemStack held;
    private ItemEntity drop;
    private ItemFrame frame;

    boolean capture(Minecraft game) {
        if (ticks >= 117) return false;
        var player = game.player;
        var inventory = player.getInventory();
        if (++ticks == 1) {
            camera = game.options.getCameraType();
            held = player.getMainHandItem();
            inventory.setItem(inventory.selected, new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get()));
            game.options.setCameraType(CameraType.FIRST_PERSON);
        }
        player.setYRot(0);
        if (ticks > 30 && ticks <= 62) {
            // Side view of the held item rather than looking straight down its edge.
            player.yBodyRot = player.yBodyRotO = 54;
        }
        player.setXRot(ticks < 62 ? 5 : 15);
        if (ticks == 30) {
            grab(game, "first");
            game.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        } else if (ticks == 62) {
            grab(game, "third");
            inventory.setItem(inventory.selected, held);
            game.options.setCameraType(CameraType.FIRST_PERSON);
            frame = new ItemFrame(game.level, player.blockPosition().south(3).above(), Direction.NORTH);
            frame.setItem(new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get()));
            game.level.putNonPlayerEntity(frame.getId(), frame);
            drop = new ItemEntity(game.level, player.getX() + 0.65, player.getY() + 0.72,
                    player.getZ() + 1.8, new ItemStack(ModItems.SEA_PLATINUM_KNIFE.get()));
            drop.setNoGravity(true);
            drop.setDeltaMovement(Vec3.ZERO);
            game.level.putNonPlayerEntity(drop.getId(), drop);
        } else if (ticks == 90) {
            grab(game, "frame");
            frame.discard();
            drop.discard();
            compare = true;
        } else if (ticks == 117) {
            grab(game, "comparison");
            compare = false;
            game.options.setCameraType(camera);
        }
        return true;
    }

    private static void grab(Minecraft game, String name) {
        Screenshot.grab(game.gameDirectory, "knife-" + name + ".png", game.getMainRenderTarget(), msg -> {});
    }

    @SubscribeEvent
    public static void comparison(RenderGuiEvent.Post event) {
        if (!compare) return;
        var gui = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        var tools = List.of(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get(),
                vectorwing.farmersdelight.common.registry.ModItems.GOLDEN_KNIFE.get(),
                vectorwing.farmersdelight.common.registry.ModItems.DIAMOND_KNIFE.get(),
                vectorwing.farmersdelight.common.registry.ModItems.NETHERITE_KNIFE.get(),
                ModItems.SEA_PLATINUM_KNIFE.get());
        int w = gui.guiWidth(), h = gui.guiHeight();
        int step = Math.min(104, (w - 24) / tools.size()), y = h / 2;
        gui.fill(0, 0, w, h, 0xff101c28);
        gui.drawCenteredString(font, "AQUATIC DELIGHT   /   SEA PLATINUM KNIFE", w / 2, y - 99, 0xffdae9fb);
        for (int i = 0; i < tools.size(); i++) {
            int x = w / 2 + (i - 2) * step;
            var stack = new ItemStack(tools.get(i));
            gui.fill(x - step / 2 + 2, y - 62, x + step / 2 - 2, y + 57,
                    i == 4 ? 0xff334f69 : 0xff223444);
            gui.pose().pushPose();
            gui.pose().translate(x - 40, y - 53, 0);
            gui.pose().scale(5, 5, 1);
            gui.renderItem(stack, 0, 0);
            gui.pose().popPose();
            gui.drawCenteredString(font, stack.getHoverName(), x, y + 34, 0xfff2f6fc);
        }
        gui.drawCenteredString(font, "Farmer's Delight  1.3.4     /     Aquatic Delight  0.1.9", w / 2, y + 85, 0xffacc8da);
    }
}
