package aquaticdelight.compat.curios;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.util.List;
import java.util.function.Consumer;

/** Safe to call with or without Curios after Forge has assembled the mod list. */
public final class CuriosCompat {
    public static final String BACK = "back";

    private CuriosCompat() {}

    /** Live equipment, not a copy. Read only, do not cache across ticks or send over the network. */
    public record Equipped(String slot, int index, ItemStack stack) {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("curios");
    }

    public static int slotCount(Player player, String slot) {
        return isLoaded() ? CuriosIntegration.slotCount(player, slot) : 0;
    }

    public static List<Equipped> equipped(Player player) {
        return isLoaded() ? CuriosIntegration.equipped(player) : List.of();
    }

    /** Functional stacks only, in ascending slot index order. */
    public static List<Equipped> equipped(Player player, String slot) {
        return isLoaded() ? CuriosIntegration.equipped(player, slot) : List.of();
    }

    public static boolean isEquipped(Player player, String slot, Item item) {
        return equipped(player, slot).stream().anyMatch(entry -> entry.stack().is(item));
    }

    /**
     * Update item data on the server thread only if the same stack still occupies this slot.
     * The callback must not move, replace or consume the equipped item.
     */
    public static boolean update(ServerPlayer player, Equipped expected, Consumer<ItemStack> change) {
        return isLoaded() && player.serverLevel().getServer().isSameThread() && !player.isRemoved()
                && CuriosIntegration.update(player, expected, change);
    }
}
