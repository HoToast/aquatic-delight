package aquaticdelight.basket;

import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

public final class BasketSmoke {
    static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Basket test: " + message);
    }

    static ItemStack basket() { return new ItemStack(ModItems.FISH_BASKET.get()); }
    static BasketStorage read(ItemStack stack) { return new BasketStorage(stack, () -> {}); }

    public static void run(ServerLevel level) {
        var player = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("7af133b1-ad8b-438e-bb74-40c8a3448835"), "BasketQA"));
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 28);
        player.setPos(pos.getCenter().add(2, 0, 0));
        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i : List.of(0, 2, 3, 5, 6, 7, 8)) grid.setItem(i, new ItemStack(i < 3 ? Items.STRING : Items.BAMBOO));
        var crafted = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow()
                .assemble(grid, level.registryAccess());
        check(crafted.is(ModItems.FISH_BASKET.get()) && crafted.getCount() == 1 && crafted.getMaxStackSize() == 1
                && !crafted.isDamageableItem() && BasketStorage.enabled(crafted) && read(crafted).isEmpty(), "recipe");
        var full = read(crafted);
        int pelagic = aquaticdelight.smoke.BluefinSmoke.hasSteak() ? 14 : 13;
        int misc = aquaticdelight.recipe.SnowCrabCompat.available() ? 10 : 9;
        check(full.pages.stream().map(p -> p.cells().size()).toList().equals(List.of(8,pelagic,5,4,misc,2)), "layout " + full.cells);
        check(full.space(new ItemStack(ModItems.CUTTLEFISH_TENTACLES.get())) == 64, "tentacles");
        for (var excluded : List.of(ModItems.COOKED_CUTTLEFISH_TENTACLES.get(), ModItems.TAKOYAKI.get(),
                ModItems.RAW_FISH_BALL_SKEWER.get(), ModItems.GRILLED_FISH_BALL_SKEWER.get(),
                aquaticexpansion.registry.ModItems.CUTTLEBONE.get(), ModItems.COOKED_CRAB_MEAT.get(), ModItems.CRAB_FRIED_RICE.get(),
                ModItems.SEAFOOD_FRIED_RICE.get(), ModItems.SEAFOOD_PAELLA.get(), ModItems.ULTIMATE_UMAMI_FRIED_RICE.get())) {
            check(full.space(new ItemStack(excluded)) == 0, "forbidden " + excluded);
        }
        long allowed = ForgeRegistries.ITEMS.getValues().stream().filter(i -> full.space(new ItemStack(i)) > 0).count();
        check(allowed == 19 + pelagic + misc && full.space(basket()) == 0 && full.space(new ItemStack(Items.PUFFERFISH)) == 0, "allowlist");
        for (int i = 0; i < full.cells.size(); i++) {
            var cell = full.cells.get(i);
            var source = new ItemStack(cell.item(), 65);
            check(cell.limit() == 64 && !full.canPlaceItem((i + 1) % full.cells.size(), source)
                    && full.insert(source) == 64 && source.getCount() == 1 && full.insert(source) == 0, "capacity " + cell);
        }
        full.toggle();
        check(!BasketStorage.enabled(crafted), "toggle");
        var serialized = ItemStack.of(crafted.save(new CompoundTag()));
        assertFull(serialized);
        transfer(level, player, pos.north(6), serialized.copy());
        menu(player);
        var layout = BasketCatalog.current;
        for (int priorMisc : List.of(4, misc - 1)) {
            var old = basket();
            try {
                var miscPage = layout.get(4);
                var before = new java.util.ArrayList<>(layout);
                before.set(4, new BasketCatalog.Page(miscPage.name(), miscPage.icon(), miscPage.cells().subList(0, priorMisc)));
                BasketCatalog.current = List.copyOf(before);
                var previous = read(old);
                for (int i = 0; i < previous.cells.size(); i++) previous.insert(new ItemStack(previous.cells.get(i).item(), i + 1));
            } finally {
                BasketCatalog.current = layout;
            }
            var restored = read(ItemStack.of(old.save(new CompoundTag())));
            for (int i = 0; i < 19 + pelagic + priorMisc; i++) {
                int index = i < 17 + pelagic + priorMisc ? i : i + misc - priorMisc;
                check(restored.getItem(index).is(full.cells.get(index).item()) && restored.getItem(index).getCount() == i + 1,
                        "basket migration " + i);
            }
        }
        recovery();
        block(level, player, pos, serialized);
        if (CuriosCompat.isLoaded()) PickupSmoke.run(level, player, pos.south(10));
        LogUtils.getLogger().info("BASKET PASS | {} dedicated slots x64, recipe, menu, migration, placement, loot, Curios={}",
                allowed, CuriosCompat.isLoaded());
    }

    private static void assertFull(ItemStack stack) {
        var storage = read(stack);
        check(!BasketStorage.enabled(stack), "setting lost");
        for (int i = 0; i < storage.cells.size(); i++) {
            var stored = storage.getItem(i);
            check(stored.is(storage.cells.get(i).item()) && stored.getCount() == 64, "data lost " + i);
        }
    }

    private static void transfer(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack input) {
        var inv = player.getInventory();
        inv.clearContent();
        player.setPos(pos.getCenter());
        inv.setItem(0, input);
        inv.dropAll();
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3));
        check(inv.isEmpty() && drops.size() == 1, "inventory drop");
        var drop = drops.get(0);
        var receiver = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("98b21d41-9fea-4b4c-96c2-77383ee5267f"), "TransferQA"));
        receiver.setPos(pos.getCenter());
        drop.setNoPickUpDelay();
        drop.playerTouch(receiver);
        check(!drop.isAlive(), "transfer");
        var received = receiver.getInventory().removeItemNoUpdate(0);
        assertFull(received);
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        var chest = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(pos);
        chest.setItem(0, received);
        assertFull(chest.removeItemNoUpdate(0));
        level.removeBlock(pos, false);
        player.setPos(pos.south(6).getCenter().add(2, 0, 0));
        LogUtils.getLogger().info("BASKET TRANSFER PASS | inventory drop, pickup by second player, chest");
    }

    private static void menu(ServerPlayer player) {
        var inv = player.getInventory();
        inv.clearContent();
        var owner = basket();
        inv.setItem(0, owner);
        var storage = read(owner);
        var menu = new BasketMenu(2, inv, storage, 0, () -> inv.getItem(0) == owner);
        for (var cell : storage.pages.get(4).cells()) {
            inv.setItem(9, new ItemStack(cell.item(), 3));
            menu.clicked(menu.size(), 0, ClickType.QUICK_MOVE, player);
            check(inv.getItem(9).isEmpty() && read(owner).countItem(cell.item()) == 3, "misc shift " + cell);
            menu.clickMenuButton(player, 5);
            int slot = storage.cells.indexOf(cell);
            menu.clicked(slot, 0, ClickType.PICKUP, player);
            check(menu.getCarried().is(cell.item()) && storage.isEmpty(), "misc take " + cell);
            menu.clicked(slot, 0, ClickType.PICKUP, player);
            check(menu.getCarried().isEmpty() && storage.countItem(cell.item()) == 3, "misc insert " + cell);
            menu.clicked(slot, 0, ClickType.PICKUP, player);
            menu.setCarried(ItemStack.EMPTY);
            menu.clickMenuButton(player, 1);
        }
        inv.setItem(9, new ItemStack(Items.COD, 9));
        menu.clicked(menu.size(), 0, ClickType.QUICK_MOVE, player);
        check(storage.countItem(Items.COD) == 9 && inv.getItem(9).isEmpty(), "shift across pages");
        int cod = storage.cells.indexOf(storage.pages.get(2).cells().get(0));
        menu.clicked(cod, 0, ClickType.PICKUP, player);
        check(menu.getCarried().isEmpty(), "hidden slot");
        check(menu.clickMenuButton(player, 3), "vanilla tab");
        menu.clicked(cod, 1, ClickType.PICKUP, player);
        check(menu.getCarried().getCount() == 5 && storage.getItem(cod).getCount() == 4, "split");
        menu.clickMenuButton(player, 1);
        menu.clicked(0, 0, ClickType.PICKUP, player);
        menu.clicked(menu.size() + 27, 0, ClickType.PICKUP, player);
        menu.clicked(3999, 0, ClickType.PICKUP, player);
        check(menu.getCarried().getCount() == 5 && inv.getItem(0) == owner && storage.getItem(0).isEmpty(), "carry lock");
        menu.clickMenuButton(player, 3);
        menu.clicked(cod, 0, ClickType.PICKUP, player);
        menu.clicked(cod, 0, ClickType.SWAP, player);
        check(inv.getItem(0) == owner && read(owner).countItem(Items.COD) == 9, "swap lock");
        menu.clicked(cod, 1, ClickType.SWAP, player);
        check(inv.getItem(1).getCount() == 9 && storage.isEmpty(), "legal swap");
        menu.clicked(cod, 1, ClickType.SWAP, player);
        menu.setCarried(new ItemStack(Items.SALMON, 6));
        menu.clicked(-999, 0, ClickType.QUICK_CRAFT, player);
        menu.clicked(cod, 1, ClickType.QUICK_CRAFT, player);
        menu.clicked(cod + 1, 1, ClickType.QUICK_CRAFT, player);
        menu.clicked(cod + 2, 1, ClickType.QUICK_CRAFT, player);
        menu.clicked(-999, 2, ClickType.QUICK_CRAFT, player);
        check(storage.countItem(Items.SALMON) == 6 && storage.getItem(cod + 2).is(Items.SALMON)
                && storage.getItem(cod + 1).isEmpty() && menu.getCarried().isEmpty(), "drag");
        menu.setCarried(new ItemStack(Items.SALMON));
        menu.clicked(cod + 1, 0, ClickType.PICKUP_ALL, player);
        check(menu.getCarried().getCount() == 7 && storage.countItem(Items.SALMON) == 0, "double click");
        menu.setCarried(ItemStack.EMPTY);
        inv.setItem(0, basket());
        menu.clicked(cod, 0, ClickType.QUICK_MOVE, player);
        check(!menu.stillValid(player) && !menu.clickMenuButton(player, 0) && read(owner).countItem(Items.COD) == 9
                && read(inv.getItem(0)).isEmpty(), "stale menu");
        inv.clearContent();
    }

    private static void recovery() {
        var original = BasketCatalog.current;
        var stack = basket();
        var storage = read(stack);
        storage.insert(new ItemStack(Items.COD, 7));
        storage.insert(new ItemStack(Items.SALMON, 2));
        try {
            BasketCatalog.current = BasketCatalog.parse(GsonHelper.parse("""
                    {"categories":[{"id":"test","name":"test","icon":"minecraft:salmon",
                    "items":[{"item":"minecraft:salmon","capacity":4},"minecraft:salmon","aquatic_delight:missing"]}]}
                    """));
            var changed = read(stack);
            check(changed.pages.size() == 2 && changed.cells.size() == 2 && changed.getItem(0).is(Items.SALMON)
                    && changed.space(new ItemStack(Items.SALMON)) == 2 && changed.space(new ItemStack(Items.COD)) == 0
                    && changed.removeItem(1, 7).getCount() == 7, "migration");
        } finally {
            BasketCatalog.current = original;
        }
        check(read(stack).countItem(Items.SALMON) == 2 && read(stack).countItem(Items.COD) == 0, "recovery");
    }

    private static void lid(ServerLevel level, ServerPlayer player, BasketEntity basket) {
        var motion = new BasketEntity.LidMotion();
        motion.move(true, 10);
        check(motion.openness(13, 0.5F) == 0.5F && motion.openness(17, 0) == 1, "smooth open");
        float before = motion.openness(14, 0);
        motion.move(false, 14);
        check(motion.openness(14, 0) == before && motion.openness(18, 0) == 0, "reverse mid-open");
        motion.reset(true);
        motion.move(false, 40);
        check(motion.openness(40, 0) == 1 && motion.openness(47, 0) == 0, "tracked open, then close");

        var pos = basket.getBlockPos();
        var other = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("98b21d41-9fea-4b4c-96c2-77383ee5267f"), "TransferQA"));
        other.setPos(player.position());
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        check(!basket.getUpdateTag().getBoolean("Open"), "initially closed");
        for (ServerPlayer viewer : List.of(player, other)) {
            basket.getBlockState().use(level, viewer, InteractionHand.MAIN_HAND, hit);
            check(viewer.containerMenu instanceof BasketMenu && viewer.containerMenu.stillValid(viewer), "block menu");
            var tag = basket.getUpdatePacket().getTag();
            check(tag != null && tag.size() == 1 && tag.getBoolean("Open"), "lid-only sync");
        }
        check(!basket.saveWithoutMetadata().contains("Open"), "viewers not saved");
        player.closeContainer();
        check(basket.getUpdateTag().getBoolean("Open"), "second viewer holds lid open");
        other.closeContainer();
        check(!basket.getUpdateTag().getBoolean("Open"), "last viewer closes lid");
        assertFull(basket.asItem());
        LogUtils.getLogger().info("BASKET LID PASS | two viewers, private contents, reversible motion");
    }

    private static void block(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack input) {
        String phase = System.getProperty("aquaticdelight.basketPhase", "normal");
        if (!phase.equals("resume")) {
            check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()), "clear area");
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            player.setItemInHand(InteractionHand.MAIN_HAND, input);
            player.setShiftKeyDown(true);
            var hit = new BlockHitResult(pos.getCenter().add(0, -0.5, 0), Direction.UP, pos.below(), false);
            var result = input.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            player.setShiftKeyDown(false);
            check(result.consumesAction() && input.isEmpty(), "sneak placement");
        }
        var block = (BasketEntity) level.getBlockEntity(pos);
        check(block != null && !block.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent(), "block capability");
        assertFull(block.asItem());
        if (phase.equals("save")) {
            LogUtils.getLogger().info("BASKET SAVE | full basket stored, auto off");
            return;
        }
        lid(level, player, block);
        check(level.destroyBlock(pos, true, player), "destroy");
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
        check(drops.size() == 1 && drops.get(0).getItem().is(ModItems.FISH_BASKET.get()), "single drop");
        assertFull(drops.get(0).getItem());
        drops.get(0).discard();
        level.removeBlock(pos.below(), false);
        LogUtils.getLogger().info("BASKET BREAK PASS | phase={} all items and setting preserved", phase);
    }
}
