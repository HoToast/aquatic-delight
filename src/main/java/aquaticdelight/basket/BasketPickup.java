package aquaticdelight.basket;

import aquaticdelight.AquaticDelight;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID)
public final class BasketPickup {
    private static final int RADIUS = 4;
    // Server thread only. A range probe posts Forge's normal permission event.
    private static boolean checking;

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.tickCount % 5 == 0) collect(player);
    }

    public static void collect(ServerPlayer player) {
        var basket = active(player);
        if (basket.isEmpty()) return;
        var area = player.getBoundingBox().inflate(RADIUS);
        BasketStorage storage = null;
        for (var drop : player.serverLevel().getEntitiesOfClass(ItemEntity.class, area,
                item -> item.isAlive() && item.getItem().isEdible() && !item.hasPickUpDelay() && player.distanceToSqr(item) <= RADIUS * RADIUS)) {
            if (storage == null) storage = storage(player, basket);
            if (!eligible(player, drop, storage)) continue;
            int result;
            checking = true;
            try {
                result = ForgeEventFactory.onItemPickup(drop, player);
            } finally {
                checking = false;
            }
            // Other listeners may cancel, handle, move the item or change the equipment.
            if (result == 0 && active(player) == basket && storage.schema == BasketCatalog.current
                    && eligible(player, drop, storage)) transfer(player, drop, storage);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void touch(EntityItemPickupEvent event) {
        if (checking || !event.getItem().getItem().isEdible() || event.getResult() != Event.Result.DEFAULT || !(event.getEntity() instanceof ServerPlayer player)) return;
        var basket = active(player);
        if (basket.isEmpty()) return;
        var storage = storage(player, basket);
        if (eligible(player, event.getItem(), storage) && transfer(player, event.getItem(), storage)) {
            // playerTouch already captured the old stack. Never let it also insert that stack.
            event.setCanceled(true);
        }
    }

    private static ItemStack active(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || player.isRemoved()) return ItemStack.EMPTY;
        var stack = Baskets.worn(player);
        return !stack.isEmpty() && BasketStorage.enabled(stack) ? stack : ItemStack.EMPTY;
    }

    private static BasketStorage storage(ServerPlayer player, ItemStack basket) {
        if (player.containerMenu instanceof BasketMenu menu && menu.storage.owner == basket && menu.stillValid(player)) {
            return menu.storage;
        }
        return new BasketStorage(basket, () -> {});
    }

    private static boolean eligible(ServerPlayer player, ItemEntity drop, BasketStorage storage) {
        if (!drop.isAlive() || drop.level() != player.level() || drop.hasPickUpDelay()
                || player.distanceToSqr(drop) > RADIUS * RADIUS || storage.space(drop.getItem()) == 0) return false;
        // 1.20.1 exposes the pickup target as Owner in save data. getOwner() returns the thrower.
        var data = new CompoundTag();
        drop.addAdditionalSaveData(data);
        if (data.getShort("PickupDelay") != 0
                || data.hasUUID("Owner") && !player.getUUID().equals(data.getUUID("Owner"))) return false;
        return player.level().clip(new ClipContext(player.getEyePosition(), drop.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    private static boolean transfer(ServerPlayer player, ItemEntity drop, BasketStorage storage) {
        var remainder = drop.getItem().copy();
        int moved = storage.insert(remainder);
        if (moved == 0) return false;
        var taken = drop.getItem().copyWithCount(moved);
        if (remainder.isEmpty()) drop.discard();
        else drop.setItem(remainder);
        ForgeEventFactory.firePlayerItemPickupEvent(player, drop, taken);
        player.awardStat(Stats.ITEM_PICKED_UP.get(taken.getItem()), moved);
        player.onItemPickup(drop);
        return true;
    }

    private BasketPickup() {}
}
