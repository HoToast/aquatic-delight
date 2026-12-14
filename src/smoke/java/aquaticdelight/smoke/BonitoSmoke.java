package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.util.FakePlayerFactory;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.List;
import java.util.UUID;

final class BonitoSmoke {
    private static final Item DRIED = ModItems.DRIED_BONITO.get();
    private static final Item FLAKES = ModItems.BONITO_FLAKES.get();
    private static final Item IRON = vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get();
    private final BlockPos first;
    private final BlockPos second;
    private final ServerLevel level;
    private final ServerPlayer one;
    private final ServerPlayer two;

    BonitoSmoke(ServerLevel level) {
        this.level = level;
        // Entity queries during ServerStartedEvent only see drops in tracked chunks.
        first = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12).east(16);
        second = first.east(6);
        one = FakePlayerFactory.getMinecraft(level);
        two = FakePlayerFactory.get(level, new GameProfile(UUID.fromString("a7520df8-737d-4133-8806-5fe852128197"), "BonitoQA"));
    }

    void run(String phase) {
        if ("resume".equals(phase)) {
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(second);
            check(board != null && board.getStoredItem().is(DRIED) && board.getStoredItem().getDamageValue() == 12,
                    "world reload");
            var knife = new ItemStack(IRON);
            for (int i = 13; i <= 32; i++) slice(board, i % 2 == 0 ? one : two, knife, i);
            check(knife.getDamageValue() == 20 && board.isEmpty(), "last slice");
            check(!board.processStoredItemUsingTool(knife, null) && knife.getDamageValue() == 20
                    && drops(second).isEmpty(), "no 33rd");
            clear(second);
            LogUtils.getLogger().info("BONITO RESUME PASS | 12 saved, 20 more flakes, no 33rd");
            return;
        }
        recipes();
        repairs();
        var board = place(first);
        try {
            var knife = new ItemStack(IRON);
            use(board, one, new ItemStack(DRIED));
            for (Item bad : List.of(Items.SHEARS, Items.IRON_AXE, Items.IRON_SWORD, Items.STICK, ModItems.MEAT_MALLET.get())) {
                var tool = new ItemStack(bad);
                use(board, one, tool);
                check(board.getStoredItem().is(DRIED) && board.getStoredItem().getDamageValue() == 0
                        && drops(first).isEmpty() && tool.getDamageValue() == 0, "invalid " + bad);
            }
            for (int i = 1; i <= 32; i++) slice(board, i % 2 == 0 ? one : two, knife, i);
            check(knife.getDamageValue() == 32 && board.isEmpty(), "32 uses");
            check(!board.processStoredItemUsingTool(knife, one) && drops(first).isEmpty()
                    && knife.getDamageValue() == 32, "empty board");

            var enchanted = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.DIAMOND_KNIFE.get());
            enchanted.enchant(Enchantments.BLOCK_FORTUNE, 3);
            enchanted.enchant(Enchantments.MOB_LOOTING, 3);
            enchanted.enchant(Enchantments.UNBREAKING, 3);
            use(board, one, new ItemStack(DRIED));
            for (int i = 1; i <= 32; i++) slice(board, one, enchanted, i);
            LogUtils.getLogger().info("BONITO enchanted knife wear={} for 32 flakes", enchanted.getDamageValue());

            use(board, one, new ItemStack(DRIED));
            var breaking = new ItemStack(IRON);
            breaking.setDamageValue(breaking.getMaxDamage() - 1);
            slice(board, one, breaking, 1);
            check(breaking.isEmpty(), "knife break");
            slice(board, null, knife, 2);
            check(knife.getDamageValue() == 33, "automation wear");
            for (int i = 3; i <= 12; i++) slice(board, one, knife, i);
            use(board, one, ItemStack.EMPTY);
            check(board.isEmpty() && drops(first).isEmpty(), "empty hand retrieval");
            var inv = one.getInventory();
            int slot = -1;
            for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(DRIED)) slot = i;
            check(slot >= 0, "pickup");
            var storage = new SimpleContainer(1);
            storage.setItem(0, inv.removeItemNoUpdate(slot));
            var moved = storage.removeItemNoUpdate(0);
            check(moved.is(DRIED) && moved.getDamageValue() == 12, "inventory");
            use(board, two, moved);
            check(board.getStoredItem().getDamageValue() == 12, "transfer");
            level.destroyBlock(first, true);
            var fish = drops(first).stream().filter(d -> d.getItem().is(DRIED)).toList();
            check(fish.size() == 1 && fish.get(0).getItem().getDamageValue() == 12, "break drops");
            var remaining = fish.get(0).getItem().copy();
            drops(first).forEach(ItemEntity::discard);
            var other = place(second);
            use(other, two, remaining);
            check(other.getStoredItem().getDamageValue() == 12, "second board");
            if ("save".equals(phase)) {
                LogUtils.getLogger().info("BONITO SAVE PASS | 12 slices, remaining 20 on second board");
            } else {
                for (int i = 13; i <= 32; i++) slice(other, one, knife, i);
                clear(second);
            }
        } finally {
            clear(first);
        }
        LogUtils.getLogger().info("BONITO PASS | recipes, repair, 32 slices, damage, tools, transfer, break, automation");
    }

    private void recipes() {
        var raw = aquaticexpansion.registry.ModItems.RAW_SKIPJACK_TUNA.get();
        var cooked = aquaticexpansion.registry.ModItems.COOKED_SKIPJACK_TUNA.get();
        var manager = level.getRecipeManager();
        var input = new SimpleContainer(new ItemStack(cooked));
        var first = manager.getRecipeFor(RecipeType.SMOKING, new SimpleContainer(new ItemStack(raw)), level).orElseThrow();
        check(first.getResultItem(level.registryAccess()).is(cooked), "first smoking");
        check(manager.getRecipeFor(RecipeType.SMELTING, input, level).isEmpty()
                && manager.getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, level).isEmpty()
                && manager.getRecipeFor(RecipeType.BLASTING, input, level).isEmpty()
                && manager.getRecipeFor(RecipeType.SMOKING, new SimpleContainer(damaged(16)), level).isEmpty(), "smoker only");
        check(manager.getRecipes().stream().filter(r -> r.getResultItem(level.registryAccess()).is(DRIED)).count() == 1,
                "one source");
        SkewerSmoke.cook(level, cooked, DRIED, RecipeType.SMOKING, 400, 0.5F);
        var result = manager.getRecipeFor(RecipeType.SMOKING, input, level).orElseThrow().assemble(input, level.registryAccess());
        check(result.is(DRIED) && result.getDamageValue() == 0 && result.getMaxDamage() == 32
                && result.getMaxStackSize() == 1 && !result.isBarVisible() && damaged(12).isBarVisible()
                && FLAKES.getDefaultInstance().getMaxStackSize() == 64 && !FLAKES.getDefaultInstance().isDamageableItem(),
                "properties");
        for (var item : List.of(DRIED, FLAKES)) {
            check(!item.isEdible() && !ComposterBlock.COMPOSTABLES.containsKey(item)
                    && item.getDefaultInstance().getRarity() == Rarity.COMMON, "ingredient " + item);
        }
    }

    private void repairs() {
        var inv = one.getInventory();
        var stack = damaged(12);
        check(!stack.isRepairable() && !stack.isEnchantable()
                && EnchantmentHelper.getAvailableEnchantmentResults(30, stack, true).isEmpty(), "enchanting");
        for (int damage : List.of(12, 18)) {
            var grid = new TransientCraftingContainer(one.inventoryMenu, 2, 2);
            grid.setItem(0, stack.copy());
            grid.setItem(1, damaged(damage));
            check(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).isEmpty(), "craft repair");
            var grind = new GrindstoneMenu(1, inv);
            grind.getSlot(0).set(stack.copy());
            grind.getSlot(1).set(damaged(damage));
            check(!grind.getSlot(2).hasItem(), "grindstone");
            rejectAnvil(damaged(damage));
        }
        rejectAnvil(new ItemStack(Items.IRON_INGOT));
        rejectAnvil(new ItemStack(aquaticexpansion.registry.ModItems.COOKED_SKIPJACK_TUNA.get()));
        for (var enchantment : List.of(Enchantments.MENDING, Enchantments.UNBREAKING)) {
            var book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, 1));
            check(!stack.isBookEnchantable(book) && !stack.canApplyAtEnchantingTable(enchantment), "book " + enchantment);
            rejectAnvil(book);
        }
        LogUtils.getLogger().info("BONITO repair and enchantment checks passed");
    }

    private void rejectAnvil(ItemStack right) {
        var anvil = new AnvilMenu(2, one.getInventory());
        anvil.getSlot(0).set(damaged(12));
        anvil.getSlot(1).set(right);
        anvil.createResult();
        check(!anvil.getSlot(2).hasItem(), "anvil " + right);
    }

    private ItemStack damaged(int damage) {
        var stack = new ItemStack(DRIED);
        stack.setDamageValue(damage);
        return stack;
    }

    private CuttingBoardBlockEntity place(BlockPos pos) {
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()) && drops(pos).isEmpty(), "QA area " + pos);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
        return (CuttingBoardBlockEntity) level.getBlockEntity(pos);
    }

    private void clear(BlockPos pos) {
        level.removeBlock(pos, false);
        level.removeBlock(pos.below(), false);
    }

    private void use(CuttingBoardBlockEntity board, ServerPlayer player, ItemStack held) {
        var pos = board.getBlockPos();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        board.getBlockState().use(level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
    }

    private void slice(CuttingBoardBlockEntity board, ServerPlayer player, ItemStack knife, int n) {
        if (player == null) check(board.processStoredItemUsingTool(knife, null), "automated cut");
        else use(board, player, knife);
        var drops = drops(board.getBlockPos());
        check(drops.size() == 1 && drops.get(0).getItem().is(FLAKES) && drops.get(0).getItem().getCount() == 1,
                "flake " + n + " " + drops + " tool=" + knife + " fish=" + board.getStoredItem() + " damage=" + board.getStoredItem().getDamageValue());
        drops.get(0).discard();
        check(n == 32 ? board.isEmpty() : board.getStoredItem().is(DRIED)
                && board.getStoredItem().getDamageValue() == n, "slice " + n + " " + board.getStoredItem());
    }

    private List<ItemEntity> drops(BlockPos pos) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Bonito test failed: " + message);
    }
}
