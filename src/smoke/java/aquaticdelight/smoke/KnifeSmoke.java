package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import aquaticexpansion.item.SeaPlatinumTier;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.List;

final class KnifeSmoke {
    private static final Item INGOT = aquaticexpansion.registry.ModItems.SEA_PLATINUM_INGOT.get();
    private static final Item KNIFE = ModItems.SEA_PLATINUM_KNIFE.get();
    private static final Item IRON = vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get();

    static void run(ServerLevel level) {
        var player = FakePlayerFactory.getMinecraft(level);
        var original = player.getMainHandItem();
        try {
            var stack = craft(level, player);
            check(stack.getItem() instanceof KnifeItem knife && knife.getTier() == SeaPlatinumTier.INSTANCE
                    && stack.getMaxDamage() == 1327 && stack.getMaxStackSize() == 1
                    && stack.getEnchantmentValue() == 12, "tier");
            for (var id : List.of("forge:tools/knives", "farmersdelight:tools/knives",
                    "farmersdelight:straw_harvesters", "minecraft:tools", "forge:tools")) {
                check(stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(id))), id);
            }
            check(!stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse("aquatic_delight:meat_mallets")))
                    && stack.canPerformAction(KnifeItem.KNIFE_DIG)
                    && stack.canPerformAction(KnifeItem.KNIFE_HARVEST), "actions");
            var mods = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
            var damage = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                    + mods.get(Attributes.ATTACK_DAMAGE).iterator().next().getAmount();
            var speed = player.getAttributeBaseValue(Attributes.ATTACK_SPEED)
                    + mods.get(Attributes.ATTACK_SPEED).iterator().next().getAmount();
            check(damage == 5.5 && speed == 2, "attributes " + damage + "/" + speed);
            var worn = stack.copy();
            worn.setDamageValue(600);
            var repaired = anvil(player, worn, new ItemStack(INGOT));
            check(repaired.is(KNIFE) && repaired.getDamageValue() == 269
                    && anvil(player, worn, new ItemStack(Items.IRON_INGOT)).isEmpty(), "repair");
            var iron = new ItemStack(IRON);
            for (var enchant : ForgeRegistries.ENCHANTMENTS) {
                check(stack.canApplyAtEnchantingTable(enchant) == iron.canApplyAtEnchantingTable(enchant),
                        "enchant parity " + enchant);
            }
            var backstab = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.parse("farmersdelight:backstabbing"));
            for (var enchant : List.of(Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.SHARPNESS, backstab)) {
                var book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant, 1));
                check(anvil(player, stack, book).getEnchantmentLevel(enchant) == 1, "book " + enchant);
            }
            var mending = worn.copy();
            mending.enchant(Enchantments.MENDING, 1);
            player.setItemInHand(InteractionHand.MAIN_HAND, mending);
            player.takeXpDelay = 0;
            var orb = new net.minecraft.world.entity.ExperienceOrb(level, player.getX(), player.getY(), player.getZ(), 5);
            orb.playerTouch(player);
            check(mending.getDamageValue() == 590, "mending orb");
            player.takeXpDelay = 0;
            var durable = stack.copy();
            durable.enchant(Enchantments.UNBREAKING, 3);
            var random = net.minecraft.util.RandomSource.create(9123);
            for (int i = 0; i < 100; i++) durable.hurt(1, random, null);
            check(durable.getDamageValue() > 0 && durable.getDamageValue() < 100, "unbreaking");
            LogUtils.getLogger().info("KNIFE WEAR PASS | 5 XP repaired 10, unbreaking III wear {}/100", durable.getDamageValue());
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            drops(level, player);
            board(level, stack);
            LogUtils.getLogger().info("KNIFE PASS | crafted, durability 1327, damage {}, speed {}, enchantability 12, "
                    + "anvil 600 -> 269, books, tags, salmon, 32 flakes, mallet exclusions", damage, speed);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, original);
        }
    }

    private static ItemStack craft(ServerLevel level, ServerPlayer player) {
        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        grid.setItem(1, new ItemStack(INGOT));
        grid.setItem(4, new ItemStack(Items.STICK));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var result = recipe.assemble(grid, level.registryAccess());
        check(recipe instanceof ShapedRecipe && result.is(KNIFE) && result.getCount() == 1
                && !result.isDamaged() && recipe.getRemainingItems(grid).stream().allMatch(ItemStack::isEmpty), "craft");
        grid.setItem(4, new ItemStack(INGOT));
        grid.setItem(1, new ItemStack(Items.STICK));
        check(!recipe.matches(grid, level), "reversed");
        grid.setItem(1, new ItemStack(INGOT));
        grid.setItem(4, new ItemStack(Items.BAMBOO));
        check(!recipe.matches(grid, level), "wrong handle");
        var small = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        small.setItem(0, new ItemStack(INGOT));
        small.setItem(2, new ItemStack(Items.STICK));
        check(recipe.matches(small, level), "2x2");
        small.setItem(1, new ItemStack(Items.STICK));
        check(!recipe.matches(small, level), "extra input");
        return result;
    }

    private static ItemStack anvil(ServerPlayer player, ItemStack left, ItemStack right) {
        var menu = new AnvilMenu(5, player.getInventory());
        menu.getSlot(0).set(left.copy());
        menu.getSlot(1).set(right);
        menu.createResult();
        return menu.getSlot(2).getItem();
    }

    private static void drops(ServerLevel level, ServerPlayer player) {
        var wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        var straw = vectorwing.farmersdelight.common.registry.ModItems.STRAW.get();
        check(Block.getDrops(wheat, level, level.getSharedSpawnPos(), null, player, player.getMainHandItem())
                .stream().anyMatch(s -> s.is(straw)), "mature wheat straw");
        var pig = EntityType.PIG.create(level);
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, pig)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(player))
                .withParameter(LootContextParams.KILLER_ENTITY, player)
                .withParameter(LootContextParams.DIRECT_KILLER_ENTITY, player)
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                .create(LootContextParamSets.ENTITY);
        var table = level.getServer().getLootData().getLootTable(EntityType.PIG.getDefaultLootTable());
        var ham = vectorwing.farmersdelight.common.registry.ModItems.HAM.get();
        int count = 0;
        for (int seed = 1; seed <= 64; seed++) {
            if (table.getRandomItems(params, (long) seed).stream().anyMatch(s -> s.is(ham))) count++;
        }
        check(count > 0 && count < 64, "pig ham " + count);
        LogUtils.getLogger().info("KNIFE LOOT PASS | straw from wheat, ham in {} of 64 pig tables", count);
    }

    private static void board(ServerLevel level, ItemStack tool) {
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        var area = new AABB(pos).inflate(2);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below())
                && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "QA area");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, ModBlocks.CUTTING_BOARD.get().defaultBlockState());
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            board.addItem(new ItemStack(Items.SALMON));
            check(board.processStoredItemUsingTool(tool, null) && board.isEmpty(), "FD salmon");
            var salmon = vectorwing.farmersdelight.common.registry.ModItems.SALMON_SLICE.get();
            var drops = level.getEntitiesOfClass(ItemEntity.class, area);
            check(drops.size() == 2 && drops.stream().map(ItemEntity::getItem).anyMatch(s -> s.is(salmon) && s.getCount() == 2)
                    && drops.stream().map(ItemEntity::getItem).anyMatch(s -> s.is(Items.BONE_MEAL) && s.getCount() == 1), "salmon outputs");
            drops.forEach(ItemEntity::discard);
            board.addItem(new ItemStack(ModItems.DRIED_BONITO.get()));
            for (int i = 1; i <= 32; i++) {
                check(board.processStoredItemUsingTool(tool, null) && tool.getDamageValue() == i + 1, "use " + i);
                check(i == 32 ? board.isEmpty() : board.getStoredItem().getDamageValue() == i, "fish wear " + i);
                var flakes = level.getEntitiesOfClass(ItemEntity.class, area);
                check(flakes.size() == 1 && flakes.get(0).getItem().is(ModItems.BONITO_FLAKES.get())
                        && flakes.get(0).getItem().getCount() == 1, "flakes " + i);
                flakes.get(0).discard();
            }
            for (var input : List.of(ModItems.MACKEREL_SLICE.get(), ModItems.BARRACUDA_CUT.get(), ModItems.FISH_PASTE.get())) {
                board.addItem(new ItemStack(input));
                check(!board.processStoredItemUsingTool(tool, null) && board.getStoredItem().is(input)
                        && tool.getDamageValue() == 33 && level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "mallet only");
                board.removeItem();
            }
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
    }

    private static void check(boolean ok, String name) {
        if (!ok) throw new IllegalStateException("Sea platinum knife: " + name);
    }
}
