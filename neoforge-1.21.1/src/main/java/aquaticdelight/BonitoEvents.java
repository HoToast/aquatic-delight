package aquaticdelight;

import aquaticdelight.registry.ModItems;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

@EventBusSubscriber(modid = AquaticDelight.MOD_ID)
public final class BonitoEvents {
    private BonitoEvents() {}

    // Vanilla can combine identical damageable items even when material repair is disabled.
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        if (event.getLeft().is(ModItems.DRIED_BONITO.get()) && !event.getRight().isEmpty()) {
            event.setCanceled(true);
        }
    }

    // FD 1.3.4 reads the main hand even when use was invoked for the off hand.
    @SubscribeEvent
    public static void onOffHand(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == InteractionHand.OFF_HAND
                && event.getLevel().getBlockEntity(event.getPos()) instanceof CuttingBoardBlockEntity board
                && board.getStoredItem().is(ModItems.DRIED_BONITO.get())) {
            event.setCanceled(true);
        }
    }
}
