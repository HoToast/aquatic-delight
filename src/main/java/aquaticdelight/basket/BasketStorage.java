package aquaticdelight.basket;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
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
        var data = contents(owner);
        for (int i = 0; i < cells.size(); i++) {
            var cell = cells.get(i);
            indices.put(cell.item(), i);
            String key = key(cell.item());
            if (data.contains(key)) {
                var stored = ItemStack.of(data.getCompound(key));
                if (stored.is(cell.item())) super.setItem(i, stored);
            }
        }
        loading = false;
    }

    private static List<Page> layout(ItemStack owner) {
        var pages = new ArrayList<>(BasketCatalog.current);
        var extra = new ArrayList<Cell>();
        for (var id : contents(owner).getAllKeys().stream().sorted().toList()) {
            var item = lookup(id);
            if (item != Items.AIR && pages.stream().flatMap(p -> p.cells().stream()).noneMatch(c -> c.item() == item)) {
                extra.add(new Cell(item, 0));
            }
        }
        split(pages, "gui.aquatic_delight.basket.recovery", Items.CHEST, extra);
        if (pages.isEmpty()) pages.add(new Page("gui.aquatic_delight.basket.recovery", Items.CHEST, List.of()));
        return List.copyOf(pages);
    }

    private static String key(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static CompoundTag contents(ItemStack owner) {
        var tag = owner.getTagElement(ROOT);
        return tag == null ? new CompoundTag() : tag.getCompound("Contents");
    }

    public static boolean enabled(ItemStack owner) {
        var tag = owner.getTagElement(ROOT);
        return tag == null || !tag.contains("Auto") || tag.getBoolean("Auto");
    }

    void toggle() {
        owner.getOrCreateTagElement(ROOT).putBoolean("Auto", !enabled(owner));
        setChanged();
    }

    @Override
    public void setChanged() {
        if (loading || owner.isEmpty()) return;
        var tag = owner.getOrCreateTagElement(ROOT);
        tag.putInt("Version", 1);
        var data = tag.getCompound("Contents");
        // Unknown registry keys are left untouched until the providing mod returns.
        for (int i = 0; i < cells.size(); i++) {
            String id = key(cells.get(i).item());
            var stack = getItem(i);
            if (stack.isEmpty()) data.remove(id);
            else data.put(id, stack.save(new CompoundTag()));
        }
        tag.put("Contents", data);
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
        if (!stored.isEmpty() && !ItemStack.isSameItemSameTags(input, stored)) return 0;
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
