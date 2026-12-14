package aquaticdelight.basket;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.UUID;

import static aquaticdelight.basket.BasketSmoke.*;

public final class PickupSmoke {
    private final ItemEntity protectedDrop;

    PickupSmoke(ItemEntity drop) { protectedDrop = drop; }

    @SubscribeEvent
    public void cancel(EntityItemPickupEvent event) {
        if (event.getItem() == protectedDrop) event.setCanceled(true);
    }

    static void run(ServerLevel level, ServerPlayer player, BlockPos pos) {
        var other = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("f08755a0-f49b-44a3-9bca-13714e54084d"), "NetQA"));
        player.setPos(pos.getCenter().add(0, -0.5, 0));
        other.setPos(player.position());
        var back = CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("back").orElseThrow();
        var second = CuriosApi.getCuriosInventory(other).resolve().orElseThrow().getStacksHandler("back").orElseThrow();
        var worn = basket();
        var reserve = basket();
        var rival = basket();
        var extra = UUID.randomUUID();
        var target = pos.east(3);
        var drop = new ItemEntity(level, target.getX()+0.5, target.getY()+0.2, target.getZ()+0.5, new ItemStack(Items.COD, 10));
        level.addFreshEntity(drop);
        player.getInventory().add(basket());
        back.getCosmeticStacks().setStackInSlot(0, basket());
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10, "inventory and cosmetic");
        back.addTransientModifier(new AttributeModifier(extra, "QA", 1, AttributeModifier.Operation.ADDITION));
        back.update();
        back.getStacks().setStackInSlot(0, worn);
        back.getStacks().setStackInSlot(1, reserve);
        second.getStacks().setStackInSlot(0, rival);
        read(worn).insert(new ItemStack(Items.COD, 60));
        read(worn).toggle();
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10 && read(reserve).isEmpty(), "disabled first basket");
        read(worn).toggle();
        drop.setDefaultPickUpDelay();
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10, "delay");
        drop.setNoPickUpDelay();
        drop.setTarget(other.getUUID());
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10, "ownership");
        drop.setTarget(null);
        var listener = new PickupSmoke(drop);
        MinecraftForge.EVENT_BUS.register(listener);
        try { BasketPickup.collect(player); }
        finally { MinecraftForge.EVENT_BUS.unregister(listener); }
        check(drop.getItem().getCount() == 10, "event protection");
        var wall = pos.east();
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(wall.above(), Blocks.STONE.defaultBlockState());
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10, "wall");
        level.removeBlock(wall, false);
        level.removeBlock(wall.above(), false);
        drop.setPos(player.position().add(3, 0, 3));
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 10, "outside sphere");
        drop.setPos(player.position().add(4, 0, 0));
        BasketPickup.collect(player);
        check(drop.isAlive() && drop.getItem().getCount() == 6 && read(worn).countItem(Items.COD) == 64, "partial");
        BasketPickup.collect(player);
        check(drop.getItem().getCount() == 6 && read(reserve).isEmpty(), "full basket");
        BasketPickup.collect(other);
        BasketPickup.collect(player);
        check(!drop.isAlive() && read(rival).countItem(Items.COD) == 6, "competing players");
        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
        level.setBlock(pos.above(), Blocks.WATER.defaultBlockState(), 2);
        var salmon = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.SALMON, 3));
        var stone = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.STONE));
        level.addFreshEntity(salmon);
        level.addFreshEntity(stone);
        player.setShiftKeyDown(true);
        BasketPickup.collect(player);
        player.setShiftKeyDown(false);
        check(!salmon.isAlive() && read(worn).countItem(Items.SALMON) == 3 && stone.isAlive(), "water");
        stone.discard();
        level.removeBlock(pos.above(), false);
        level.removeBlock(pos, false);
        var touch = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.SALMON, 2));
        level.addFreshEntity(touch);
        touch.playerTouch(player);
        check(!touch.isAlive() && read(worn).countItem(Items.SALMON) == 5
                && player.getInventory().countItem(Items.SALMON) == 0, "contact pickup");
        for (var cell : read(worn).pages.get(4).cells()) {
            var raw = new ItemEntity(level, player.getX() + 2, player.getY(), player.getZ(), new ItemStack(cell.item(), 2));
            level.addFreshEntity(raw);
            BasketPickup.collect(player);
            check(!raw.isAlive() && read(worn).countItem(cell.item()) == 2, "misc pickup " + cell);
        }
        back.getStacks().setStackInSlot(0, ItemStack.EMPTY);
        back.getStacks().setStackInSlot(1, ItemStack.EMPTY);
        back.getCosmeticStacks().setStackInSlot(0, ItemStack.EMPTY);
        back.removeModifier(extra);
        back.update();
        second.getStacks().setStackInSlot(0, ItemStack.EMPTY);
        player.getInventory().clearContent();
        LogUtils.getLogger().info("BASKET PICKUP PASS | delay, owner, event, full, water, wall, 4m, partial, two players, contact");
    }
}
