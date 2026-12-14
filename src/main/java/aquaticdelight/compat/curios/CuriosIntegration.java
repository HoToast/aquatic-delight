package aquaticdelight.compat.curios;

import aquaticdelight.compat.curios.CuriosCompat.Equipped;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Loaded only on the Curios-present path. Never retain a player capability across calls. */
final class CuriosIntegration {
    private CuriosIntegration() {}

    private static Optional<ICurioStacksHandler> handler(Player player, String slot) {
        return CuriosApi.getCuriosInventory(player).resolve().flatMap(inv -> inv.getStacksHandler(slot));
    }

    static int slotCount(Player player, String slot) {
        return handler(player, slot).map(ICurioStacksHandler::getSlots).orElse(0);
    }

    static List<Equipped> equipped(Player player) {
        var result = new ArrayList<Equipped>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv ->
                inv.getCurios().values().forEach(slots -> collect(player, slots, result)));
        return List.copyOf(result);
    }

    static List<Equipped> equipped(Player player, String slot) {
        var result = new ArrayList<Equipped>();
        handler(player, slot).ifPresent(slots -> collect(player, slots, result));
        return List.copyOf(result);
    }

    private static void collect(Player player, ICurioStacksHandler slots, List<Equipped> result) {
        for (int i = 0; i < slots.getSlots(); i++) {
            var stack = functionalStack(player, slots, i);
            if (!stack.isEmpty()) result.add(new Equipped(slots.getIdentifier(), i, stack));
        }
    }

    private static ItemStack functionalStack(Player player, ICurioStacksHandler slots, int index) {
        if (index < 0 || index >= slots.getSlots()) return ItemStack.EMPTY;
        // Cosmetic stacks are separate. Hiding a renderer does not disable the functional slot.
        var stack = slots.getStacks().getStackInSlot(index);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        var context = new SlotContext(slots.getIdentifier(), player, index, false, slots.getRenders().get(index));
        return CuriosApi.isStackValid(context, stack) ? stack : ItemStack.EMPTY;
    }

    static boolean update(ServerPlayer player, Equipped expected, Consumer<ItemStack> change) {
        var slots = handler(player, expected.slot()).orElse(null);
        if (slots == null) return false;
        var stack = functionalStack(player, slots, expected.index());
        if (stack.isEmpty() || stack != expected.stack()) return false;
        change.accept(stack);
        slots.getStacks().setStackInSlot(expected.index(), stack);
        return true;
    }
}
