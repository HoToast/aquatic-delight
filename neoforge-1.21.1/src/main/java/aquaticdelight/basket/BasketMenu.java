package aquaticdelight.basket;

import aquaticdelight.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.BooleanSupplier;

public final class BasketMenu extends AbstractContainerMenu {
    public static final int TOGGLE = 0;
    final BasketStorage storage;
    private BasketEntity placedBasket;
    private final int lock;
    private final BooleanSupplier valid;
    private final DataSlot page = DataSlot.standalone();
    private final DataSlot auto = DataSlot.standalone();

    static BasketMenu client(int id, Inventory inventory, FriendlyByteBuf buf) {
        int lock = buf.readInt();
        return new BasketMenu(id, inventory, new BasketStorage(ItemStack.EMPTY, BasketCatalog.read(buf), () -> {}),
                lock, () -> true);
    }

    BasketMenu(int id, Inventory inventory, BasketStorage storage, int lock, BooleanSupplier valid) {
        super(Baskets.MENU.get(), id);
        this.storage = storage;
        this.lock = lock;
        this.valid = valid;
        addDataSlot(page);
        addDataSlot(auto);
        auto.set(BasketStorage.enabled(storage.owner) ? 1 : 0);
        int index = 0;
        for (int p = 0; p < pages().size(); p++) {
            for (int i = 0; i < pages().get(p).cells().size(); i++) {
                addSlot(new SeafoodSlot(index++, p, 8 + i % 9 * 18, 34 + i / 9 * 18));
            }
        }
        for (int i = 0; i < 36; i++) {
            int slot = (i + 9) % 36;
            addSlot(new Slot(inventory, slot, 8 + i % 9 * 18, i < 27 ? 92 + i / 9 * 18 : 150) {
                @Override public boolean mayPickup(Player player) { return slot != lock; }
                @Override public boolean mayPlace(ItemStack stack) { return slot != lock; }
            });
        }
    }

    // Only a successfully opened, server-side block menu owns a lid.
    void openLid(BasketEntity basket) {
        if (placedBasket == null) {
            placedBasket = basket;
            basket.changeViewers(1);
        }
    }

    @Override
    public void removed(Player player) {
        if (placedBasket != null) {
            placedBasket.changeViewers(-1);
            placedBasket = null;
        }
        super.removed(player);
    }

    private final class SeafoodSlot extends Slot {
        private final int tab;

        SeafoodSlot(int index, int tab, int x, int y) {
            super(storage, index, x, y);
            this.tab = tab;
        }

        @Override public boolean isActive() { return tab == page.get(); }
        @Override public boolean mayPickup(Player player) { return isActive(); }
        @Override public boolean mayPlace(ItemStack stack) {
            return isActive() && storage.canPlaceItem(getContainerSlot(), stack);
        }
        @Override public int getMaxStackSize() { return storage.cells.get(getContainerSlot()).limit(); }
        @Override public int getMaxStackSize(ItemStack stack) { return storage.limit(getContainerSlot(), stack); }
    }

    public List<BasketCatalog.Page> pages() { return storage.pages; }
    public int page() { return page.get(); }
    public boolean collecting() { return auto.get() != 0; }
    public int size() { return storage.cells.size(); }
    public BasketCatalog.Cell cell(int index) { return storage.cells.get(index); }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide || (player.isAlive() && !player.isSpectator()
                && storage.schema == BasketCatalog.current && storage.owner.is(ModItems.FISH_BASKET.get())
                && !storage.owner.isEmpty() && valid.getAsBoolean());
    }

    @Override
    public void broadcastChanges() {
        if (!storage.owner.isEmpty()) auto.set(BasketStorage.enabled(storage.owner) ? 1 : 0);
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player) || button < 0 || button > pages().size()) return false;
        if (button == TOGGLE) {
            if (!player.level().isClientSide) {
                storage.toggle();
                auto.set(BasketStorage.enabled(storage.owner) ? 1 : 0);
            }
        } else page.set(button - 1);
        return true;
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (!stillValid(player) || (index < 0 && index != -999) || index >= slots.size()) return;
        if (index >= 0 && !slots.get(index).isActive()) return;
        if (type == ClickType.SWAP && (button == lock || button < 0 || (button > 8 && button != 40))) return;
        if (index >= size() && slots.get(index).getContainerSlot() == lock) return;
        if (index == -999 && type != ClickType.PICKUP && type != ClickType.QUICK_CRAFT) return;
        super.clicked(index, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack before = source.copy();
        if (index < size()) {
            if (!moveItemStackTo(source, size(), slots.size(), true)) return ItemStack.EMPTY;
        } else if (storage.insert(source) == 0) return ItemStack.EMPTY;
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, source);
        return before;
    }
}
