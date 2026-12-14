package aquaticdelight;

import aquaticdelight.registry.ModItems;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID)
public final class BonitoEvents {
    private BonitoEvents() {}

    // Vanilla can combine identical damageable items even when material repair is disabled.
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        if (event.getLeft().is(ModItems.DRIED_BONITO.get()) && !event.getRight().isEmpty()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onGrindstone(GrindstoneEvent.OnPlaceItem event) {
        if (event.getTopItem().is(ModItems.DRIED_BONITO.get()) || event.getBottomItem().is(ModItems.DRIED_BONITO.get())) {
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
