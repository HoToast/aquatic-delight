package aquaticdelight.basket;

import aquaticdelight.AquaticDelight;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = AquaticDelight.MOD_ID)
public final class BasketPickup {
    private static final int RADIUS = 4;
    // Server thread only. A range probe posts Forge's normal permission event.
    private static boolean checking;

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.tickCount % 5 == 0) collect(player);
    }

    public static void collect(ServerPlayer player) {
        var basket = active(player);
        if (basket.isEmpty()) return;
        var area = player.getBoundingBox().inflate(RADIUS);
        BasketStorage storage = null;
        for (var drop : player.serverLevel().getEntitiesOfClass(ItemEntity.class, area,
                item -> item.isAlive() && item.getItem().getFoodProperties(player) != null && !item.hasPickUpDelay() && player.distanceToSqr(item) <= RADIUS * RADIUS)) {
            if (storage == null) storage = storage(player, basket);
            if (!eligible(player, drop, storage)) continue;
            TriState result;
            checking = true;
            try {
                result = EventHooks.fireItemPickupPre(drop, player).canPickup();
            } finally {
                checking = false;
            }
            // Other listeners may cancel, handle, move the item or change the equipment.
            if (result == TriState.DEFAULT && active(player) == basket && storage.schema == BasketCatalog.current
                    && eligible(player, drop, storage)) transfer(player, drop, storage);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void touch(ItemEntityPickupEvent.Pre event) {
        if (checking || event.canPickup() != TriState.DEFAULT || !(event.getPlayer() instanceof ServerPlayer player)
                || event.getItemEntity().getItem().getFoodProperties(player) == null) return;
        var basket = active(player);
        if (basket.isEmpty()) return;
        var storage = storage(player, basket);
        if (eligible(player, event.getItemEntity(), storage) && transfer(player, event.getItemEntity(), storage)) {
            // playerTouch already captured the old stack. Never let it also insert that stack.
            event.setCanPickup(TriState.FALSE);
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
        if (drop.getTarget() != null && !player.getUUID().equals(drop.getTarget())) return false;
        return player.level().clip(new ClipContext(player.getEyePosition(), drop.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    private static boolean transfer(ServerPlayer player, ItemEntity drop, BasketStorage storage) {
        var original = drop.getItem().copy();
        var remainder = original.copy();
        int moved = storage.insert(remainder);
        if (moved == 0) return false;
        drop.setItem(remainder);
        if (remainder.isEmpty()) drop.discard();
        EventHooks.fireItemPickupPost(drop, player, original);
        player.awardStat(Stats.ITEM_PICKED_UP.get(original.getItem()), moved);
        player.onItemPickup(drop);
        return true;
    }

    private BasketPickup() {}
}
