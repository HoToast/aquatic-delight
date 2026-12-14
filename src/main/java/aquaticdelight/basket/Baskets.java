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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.BooleanSupplier;

public final class Baskets {
    private static final String ID = "fish_basket";
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AquaticDelight.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, AquaticDelight.MOD_ID);
    public static final RegistryObject<BlockEntityType<BasketEntity>> ENTITY = ENTITIES.register(ID,
            () -> BlockEntityType.Builder.of(BasketEntity::new, ModBlocks.FISH_BASKET.get()).build(null));
    public static final RegistryObject<MenuType<BasketMenu>> MENU = MENUS.register(ID,
            () -> IForgeMenuType.create(BasketMenu::client));
    private static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, ID), () -> "1", "1"::equals, "1"::equals);

    private record Open() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        MENUS.register(bus);
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener((ResourceManagerReloadListener) BasketCatalog::reload));
        NETWORK.messageBuilder(Open.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((request, buf) -> {}).decoder(buf -> new Open())
                .consumerMainThread((request, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) openWorn(player);
                }).add();
    }

    public static void requestOpen() {
        NETWORK.sendToServer(new Open());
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
        NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inv, user) ->
                new BasketMenu(id, inv, storage, lock, valid), storage.owner.getHoverName()), buf -> {
            buf.writeInt(lock);
            BasketCatalog.write(buf, storage.pages);
        });
    }

    private Baskets() {}
}
