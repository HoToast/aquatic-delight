package aquaticdelight.compat.curios.client;

import aquaticdelight.compat.curios.CuriosCompat;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.function.Supplier;

/**
 * Client setup entry point for future renderers. Keep renderer factories in this package,
 * behind the Curios presence check. Curios dispatches rendering according to slot visibility.
 */
public final class CuriosRenderers {
    private CuriosRenderers() {}

    public static void register(Item item, Supplier<ICurioRenderer> factory) {
        if (CuriosCompat.isLoaded()) CuriosRendererRegistry.register(item, factory);
    }
}
