package aquaticdelight.basket;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static aquaticdelight.basket.BasketCatalog.*;

/** A live menu view. Persist mutations immediately, never write a stale snapshot on close. */
public final class BasketStorage extends SimpleContainer {
    private static final String ROOT = "AquaticBasket";
    final List<Page> schema = BasketCatalog.current;
    final List<Page> pages;
    final List<Cell> cells;
    final ItemStack owner;
    private final Map<Item, Integer> indices = new HashMap<>();
    private final Runnable dirty;
    private boolean loading = true;

    public BasketStorage(ItemStack basket, Runnable dirty) {
        this(basket, layout(basket), dirty);
    }

    BasketStorage(ItemStack owner, List<Page> pages, Runnable dirty) {
        super(pages.stream().mapToInt(p -> p.cells().size()).sum());
        this.owner = owner;
        this.pages = pages;
        this.dirty = dirty;
        cells = pages.stream().flatMap(p -> p.cells().stream()).toList();
        for (int i = 0; i < cells.size(); i++) indices.put(cells.get(i).item(), i);
        // Item identity, not the visual slot number, survives a category reload.
        contents(owner).nonEmptyStream().forEach(stack -> {
            Integer slot = indices.get(stack.getItem());
            if (slot != null) super.setItem(slot, stack);
        });
        loading = false;
    }

    private static List<Page> layout(ItemStack owner) {
        var pages = new ArrayList<>(BasketCatalog.current);
        var extra = new ArrayList<Cell>();
        contents(owner).nonEmptyStream().forEach(stack -> {
            if (pages.stream().flatMap(p -> p.cells().stream()).noneMatch(c -> stack.is(c.item()))) {
                extra.add(new Cell(stack.getItem(), 0));
            }
        });
        split(pages, "gui.aquatic_delight.basket.recovery", Items.CHEST, extra);
        if (pages.isEmpty()) pages.add(new Page("gui.aquatic_delight.basket.recovery", Items.CHEST, List.of()));
        return List.copyOf(pages);
    }

    private static ItemContainerContents contents(ItemStack owner) {
        return owner.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    public static boolean enabled(ItemStack owner) {
        var tag = owner.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(ROOT);
        return !tag.contains("Auto") || tag.getBoolean("Auto");
    }

    void toggle() {
        boolean next = !enabled(owner);
        CustomData.update(DataComponents.CUSTOM_DATA, owner, tag -> {
            var options = tag.getCompound(ROOT);
            options.putBoolean("Auto", next);
            tag.put(ROOT, options);
        });
        dirty.run();
    }

    @Override
    public void setChanged() {
        if (loading || owner.isEmpty()) return;
        var stacks = new ArrayList<ItemStack>();
        for (int i = 0; i < cells.size(); i++) {
            var stack = getItem(i);
            if (!stack.isEmpty()) stacks.add(stack);
        }
        if (stacks.isEmpty()) owner.remove(DataComponents.CONTAINER);
        else owner.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stacks));
        dirty.run();
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return index >= 0 && index < cells.size() && cells.get(index).accepts(stack)
                && getItem(index).getCount() <= limit(index, stack);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        if (!owner.isEmpty() && !stack.isEmpty()
                && (!canPlaceItem(index, stack) || stack.getCount() > limit(index, stack))) return;
        super.setItem(index, stack);
    }

    int limit(int index, ItemStack stack) {
        return Math.min(cells.get(index).limit(), stack.getMaxStackSize());
    }

    @Override
    public boolean canAddItem(ItemStack input) {
        return space(input) > 0;
    }

    @Override
    public ItemStack addItem(ItemStack input) {
        var remainder = input.copy();
        insert(remainder);
        return remainder;
    }

    public int space(ItemStack input) {
        int index = indices.getOrDefault(input.getItem(), -1);
        if (!canPlaceItem(index, input)) return 0;
        var stored = getItem(index);
        if (!stored.isEmpty() && !ItemStack.isSameItemSameComponents(input, stored)) return 0;
        return Math.max(0, limit(index, input) - stored.getCount());
    }

    /** Shared by shift-click and pickup. The argument retains only the remainder. */
    public int insert(ItemStack input) {
        int moved = Math.min(space(input), input.getCount());
        if (moved <= 0) return 0;
        int index = indices.get(input.getItem());
        var stored = getItem(index);
        if (stored.isEmpty()) setItem(index, input.split(moved));
        else {
            stored.grow(moved);
            input.shrink(moved);
            setChanged();
        }
        return moved;
    }
}
