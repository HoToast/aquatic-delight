package aquaticdelight.basket;

import aquaticdelight.registry.ModBlocks;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

import static aquaticdelight.basket.BasketSmoke.*;

public final class BluefinBasketSmoke {
    public static void legacy() {
        check(read(basket()).pages.get(1).cells().size() == 13, "legacy pelagic");
    }

    public static void run(ServerLevel level, Item raw, Item slice, List<Item> forbidden) {
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "TunaBasketQA"));
        var inv = player.getInventory();
        var back = CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("back").orElseThrow().getStacks();
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 28);
        player.setPos(pos.getCenter());
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()), "basket site");
        var pages = BasketCatalog.current;
        var ocean = pages.get(1);
        check(pages.size() == 6 && ocean.cells().size() == 14 && ocean.cells().get(12).item() == raw
                && ocean.cells().get(13).item() == slice, "pelagic layout");
        var counts = new LinkedHashMap<Item, Integer>();
        var old = basket();
        CompoundTag saved;
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, ModBlocks.FISH_BASKET.get().defaultBlockState());
        var block = (BasketEntity) level.getBlockEntity(pos);
        try {
            var previous = new ArrayList<>(pages);
            previous.set(1, new BasketCatalog.Page(ocean.name(), ocean.icon(), ocean.cells().subList(0, 12)));
            BasketCatalog.current = List.copyOf(previous);
            var storage = read(old);
            for (var cell : storage.cells) {
                int n = counts.size() + 1;
                counts.put(cell.item(), n);
                check(storage.insert(new ItemStack(cell.item(), n)) == n, "old stack");
            }
            inv.setItem(0, ItemStack.of(old.save(new CompoundTag())));
            back.setStackInSlot(0, ItemStack.of(old.save(new CompoundTag())));
            block.install(old);
            saved = block.saveWithFullMetadata();
        } finally {
            BasketCatalog.current = pages;
        }
        block.load(saved);
        for (var storage : List.of(read(inv.getItem(0)), read(back.getStackInSlot(0)), block.storage())) {
            check(counts.size() == 41 && storage.cells.size() == 43, "migration count");
            for (int i = 0; i < storage.cells.size(); i++) {
                var cell = storage.cells.get(i);
                var stack = storage.getItem(i);
                check(cell.limit() == 64 && stack.getCount() == counts.getOrDefault(cell.item(), 0)
                        && (stack.isEmpty() || stack.is(cell.item())), "migration " + i);
            }
            for (var item : forbidden) check(storage.insert(new ItemStack(item)) == 0, "forbidden " + item);
        }
        level.removeBlock(pos, false);
        level.removeBlock(pos.below(), false);
        var owner = inv.getItem(0);
        var storage = read(owner);
        var menu = new BasketMenu(2, inv, storage, 0, () -> inv.getItem(0) == owner);
        for (var item : List.of(raw, slice)) {
            int index = item == raw ? 20 : 21;
            inv.setItem(9, new ItemStack(item, 5));
            menu.clicked(menu.size(), 0, ClickType.QUICK_MOVE, player);
            check(inv.getItem(9).isEmpty() && storage.getItem(index).getCount() == 5, "shift");
            menu.clickMenuButton(player, 2);
            menu.clicked(index, 0, ClickType.PICKUP, player);
            check(menu.getCarried().is(item) && storage.getItem(index).isEmpty(), "withdraw");
            menu.clicked(index, 0, ClickType.PICKUP, player);
            check(menu.getCarried().isEmpty() && read(owner).countItem(item) == 5, "store");
            menu.clickMenuButton(player, 1);
            var worn = back.getStackInSlot(0);
            check(read(worn).insert(new ItemStack(item, 63)) == 63, "prefill");
            var drop = new ItemEntity(level, player.getX()+2, player.getY(), player.getZ(), new ItemStack(item, 3));
            level.addFreshEntity(drop);
            BasketPickup.collect(player);
            BasketPickup.collect(player);
            check(drop.isAlive() && drop.getItem().getCount() == 2 && read(worn).countItem(item) == 64
                    && read(worn).space(new ItemStack(item)) == 0 && read(owner).countItem(item) == 5, "partial " + item);
            drop.discard();
        }
        back.setStackInSlot(0, ItemStack.EMPTY);
        inv.clearContent();
    }
}
