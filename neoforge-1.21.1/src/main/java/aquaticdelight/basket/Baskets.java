package aquaticdelight.basket;

import aquaticdelight.AquaticDelight;
import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.BooleanSupplier;

public final class Baskets {
    private static final String ID = "fish_basket";
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AquaticDelight.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AquaticDelight.MOD_ID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BasketEntity>> ENTITY = ENTITIES.register(ID,
            () -> BlockEntityType.Builder.of(BasketEntity::new, ModBlocks.FISH_BASKET.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<BasketMenu>> MENU = MENUS.register(ID,
            () -> IMenuTypeExtension.create(BasketMenu::client));
    private record Open() implements CustomPacketPayload {
        static final Type<Open> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, ID));

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        MENUS.register(bus);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener((ResourceManagerReloadListener) BasketCatalog::reload));
        bus.addListener((RegisterPayloadHandlersEvent event) ->
                event.registrar("1").playToServer(Open.TYPE, StreamCodec.unit(new Open()), (request, context) -> {
                    if (context.player() instanceof ServerPlayer player) openWorn(player);
                }));
    }

    public static void requestOpen() {
        PacketDistributor.sendToServer(new Open());
    }

    public static ItemStack worn(Player player) {
        for (var entry : CuriosCompat.equipped(player, CuriosCompat.BACK)) {
            if (entry.stack().is(ModItems.FISH_BASKET.get())) return entry.stack();
        }
        return ItemStack.EMPTY;
    }

    public static void openWorn(ServerPlayer player) {
        var stack = worn(player);
        if (stack.isEmpty() || player.containerMenu != player.inventoryMenu) return;
        open(player, new BasketStorage(stack, () -> {}), -1, () -> worn(player) == stack);
    }

    static void openHand(ServerPlayer player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        int lock = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40;
        open(player, new BasketStorage(stack, player.getInventory()::setChanged), lock,
                () -> player.getItemInHand(hand) == stack);
    }

    static void open(ServerPlayer player, BasketStorage storage, int lock, BooleanSupplier valid) {
        if (!player.isAlive() || player.isSpectator() || !valid.getAsBoolean()) return;
        player.openMenu(new SimpleMenuProvider((id, inv, user) ->
                new BasketMenu(id, inv, storage, lock, valid), storage.owner.getHoverName()), buf -> {
            buf.writeInt(lock);
            BasketCatalog.write(buf, storage.pages);
        });
    }

    private Baskets() {}
}
