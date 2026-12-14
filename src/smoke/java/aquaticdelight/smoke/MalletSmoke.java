package aquaticdelight.smoke;

import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class MalletSmoke {
    private static final String AD = "aquatic_delight:";
    private static final String AE = "aquatic_expansion:";
    private static final String SOUND = "minecraft:block.packed_mud.place";

    static void run(ServerLevel level) {
        var paste = ModItems.FISH_PASTE.get();
        var ball = ModItems.FISH_BALL.get();
        var cookedPaste = ModItems.COOKED_FISH_PASTE.get();
        var cookedBall = ModItems.COOKED_FISH_BALL.get();
        var mallet = craft(level);
        var knife = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get());
        check(mallet.getMaxDamage() == 250 && mallet.getMaxStackSize() == 1 && mallet.getRarity() == Rarity.COMMON
                && mallet.getItem().isValidRepairItem(mallet, new ItemStack(Items.IRON_INGOT))
                && !mallet.getItem().isValidRepairItem(mallet, new ItemStack(Items.IRON_NUGGET)), "tool");
        var player = FakePlayerFactory.getMinecraft(level);
        var modifiers = mallet.getAttributeModifiers(EquipmentSlot.MAINHAND);
        player.getAttributes().addTransientAttributeModifiers(modifiers);
        try {
            check(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == 3
                    && Math.abs(player.getAttributeValue(Attributes.ATTACK_SPEED) - 1.2) < 0.0001, "player stats");
        } finally {
            player.getAttributes().removeAttributeModifiers(modifiers);
        }
        for (String tag : List.of("forge:tools/knives", "farmersdelight:tools/knives")) {
            check(!mallet.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(tag))), tag);
        }
        SkewerSmoke.tag("meat_mallets", List.of(AD + "meat_mallet"));
        SkewerSmoke.tag("raw_fish_pastes", List.of(AD + "fish_paste"));
        SkewerSmoke.tag("cooked_fish_pastes", List.of(AD + "cooked_fish_paste"));
        SkewerSmoke.tag("raw_fish_balls", List.of(AD + "fish_ball"));
        SkewerSmoke.tag("cooked_fish_balls", List.of(AD + "cooked_fish_ball"));
        foods(level, paste, cookedPaste, 2);
        foods(level, ball, cookedBall, 3);

        var expected = new HashSet<Item>();
        var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
        check(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below()) && drops(level, pos).isEmpty(), "test area");
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            var state = ModBlocks.CUTTING_BOARD.get().defaultBlockState();
            level.setBlockAndUpdate(pos, state);
            var board = (CuttingBoardBlockEntity) level.getBlockEntity(pos);
            for (String spec : List.of("minecraft:cod", "minecraft:salmon", AE + "raw_mackerel", AE + "raw_skipjack_tuna",
                    AE + "raw_grouper", AE + "raw_sea_bream", AE + "raw_parrotfish", AE + "raw_marine_angelfish",
                    AE + "raw_hairtail", AE + "raw_barracuda", AE + "raw_anglerfish")) {
                int count = switch (spec) {
                    case AE + "raw_marine_angelfish" -> 1;
                    case AE + "raw_grouper" -> 4;
                    case AE + "raw_skipjack_tuna", AE + "raw_hairtail", AE + "raw_barracuda" -> 3;
                    default -> 2;
                };
                expected.add(item(spec));
                process(level, board, mallet, item(spec), paste, count, 1);
            }
            for (String path : List.of("raw_grouper_fillet", "raw_shark_steak", "sailfish_fillet", "toothfish_fillet")) {
                var input = item(AE + path);
                expected.add(input);
                process(level, board, mallet, input, paste, 2, 0);
            }
            if (BluefinSmoke.hasSteak()) {
                var steak = item(AE + "raw_tuna_steak");
                expected.add(steak);
                process(level, board, mallet, steak, paste, 2, 0);
            }
            var portions = new HashSet<Item>();
            for (var entry : ModItems.FISH_PORTIONS) portions.add(entry.get());
            portions.add(item("farmersdelight:cod_slice"));
            portions.add(item("farmersdelight:salmon_slice"));
            for (Item input : portions) process(level, board, mallet, input, paste, 1, 0);
            expected.addAll(portions);
            process(level, board, mallet, paste, ball, 1, 0);
            expected.add(paste);
            check(mallet.getDamageValue() == expected.size(), "wear");
            var actual = new HashSet<Item>();
            int recipes = 0;
            for (var recipe : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CUTTING.get())) {
                boolean ours = recipe.getId().toString().startsWith(AD + "cutting/mallet/");
                check(recipe.getTool().test(mallet) == ours, "tool isolation " + recipe.getId());
                if (!ours) continue;
                recipes++;
                check(!recipe.getTool().test(knife) && SOUND.equals(recipe.getSoundEventID())
                        && recipe.getRollableResults().stream().allMatch(r -> r.getChance() == 1), "recipe " + recipe.getId());
                for (var input : recipe.getIngredients().get(0).getItems()) {
                    check(actual.add(input.getItem()), "overlap " + input);
                }
            }
            check(recipes == (BluefinSmoke.hasSteak() ? 19 : 18) && expected.equals(actual), "input set " + actual);
            for (Item bad : List.of(Items.PUFFERFISH, Items.TROPICAL_FISH, item(AE + "raw_cuttlefish"),
                    ModItems.SCALLION.get(), ModItems.RAW_FISH_SKEWER.get(), cookedPaste, ball, cookedBall)) {
                reject(level, board, bad, mallet);
            }
            reject(level, board, paste, knife);
            // Switch tools on the same board, including its recipe cache.
            process(level, board, knife, item(AE + "raw_mackerel"), ModItems.MACKEREL_SLICE.get(), 2, 1);
            process(level, board, mallet, item(AE + "raw_mackerel"), paste, 2, 1);
            process(level, board, knife, item(AE + "raw_mackerel"), ModItems.MACKEREL_SLICE.get(), 2, 1);

            var probe = new FeedbackBoard(pos, state);
            level.setBlockEntity(probe);
            process(level, probe, mallet, Items.COD, paste, 2, 1);
            check(probe.particles == Items.COD && SOUND.equals(probe.sound), "feedback " + probe.sound);
        } finally {
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
        }
        LogUtils.getLogger().info("MALLET PASS | crafting, stats, food, 6 cooks, wear, drops, "
                + "invalid actions, knife switching, sound and particle calls");
    }

    private static void foods(ServerLevel level, Item raw, Item cooked, int nutrition) {
        SkewerSmoke.eat(level, raw, 1, 0.3F);
        SkewerSmoke.eat(level, cooked, nutrition, 0.6F);
        SkewerSmoke.cook(level, raw, cooked, RecipeType.SMELTING, 200, 0.2F);
        SkewerSmoke.cook(level, raw, cooked, RecipeType.SMOKING, 100, 0.2F);
        SkewerSmoke.cook(level, raw, cooked, RecipeType.CAMPFIRE_COOKING, 600, 0);
    }

    private static ItemStack craft(ServerLevel level) {
        var player = FakePlayerFactory.getMinecraft(level);
        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        grid.setItem(0, new ItemStack(Items.IRON_NUGGET));
        grid.setItem(1, new ItemStack(Items.IRON_INGOT));
        grid.setItem(2, new ItemStack(Items.IRON_NUGGET));
        grid.setItem(4, new ItemStack(Items.STICK));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var result = recipe.assemble(grid, level.registryAccess());
        check(recipe instanceof ShapedRecipe && result.is(ModItems.MEAT_MALLET.get()) && result.getCount() == 1
                && !recipe.canCraftInDimensions(2, 2), "craft");
        grid.setItem(4, new ItemStack(Items.BAMBOO));
        check(!recipe.matches(grid, level), "stick required");
        return result;
    }

    private static boolean use(ServerLevel level, CuttingBoardBlockEntity board, ItemStack held) {
        var player = FakePlayerFactory.getMinecraft(level);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        var pos = board.getBlockPos();
        return board.getBlockState().use(level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(), Direction.UP, pos, false)).consumesAction();
    }

    static void reject(ServerLevel level, CuttingBoardBlockEntity board, Item input, ItemStack tool) {
        int damage = tool.getDamageValue();
        check(use(level, board, new ItemStack(input)), "place " + input);
        use(level, board, tool);
        check(board.removeItem().is(input) && tool.getDamageValue() == damage
                && drops(level, board.getBlockPos()).isEmpty(), "rejected " + input);
    }

    static void process(ServerLevel level, CuttingBoardBlockEntity board, ItemStack tool,
                                Item input, Item output, int count, int bones) {
        int wear = tool.getDamageValue();
        check(use(level, board, new ItemStack(input, 2)) && board.getStoredItem().is(input), "place " + input);
        int before = board.getStoredItem().getCount();
        check(use(level, board, tool) && tool.getDamageValue() == wear + 1
                && board.getStoredItem().getCount() == before - 1, "one use " + input);
        if (!board.isEmpty()) board.removeItem();
        int main = 0;
        int secondary = 0;
        for (ItemEntity drop : drops(level, board.getBlockPos())) {
            var stack = drop.getItem();
            if (stack.is(output)) main += stack.getCount();
            else if (stack.is(Items.BONE_MEAL)) secondary += stack.getCount();
            else throw new IllegalStateException("Unexpected output " + stack);
            drop.discard();
        }
        check(main == count && secondary == bones, "drops " + input + " " + main + "/" + secondary);
        LogUtils.getLogger().info("BOARD {} + {} -> {} {} and {} bone meal", input, tool.getItem(), main, output, bones);
    }

    private static List<ItemEntity> drops(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
    }

    // Observe FD's own callbacks on one extra use, without replacing processing or feedback.
    private static final class FeedbackBoard extends CuttingBoardBlockEntity {
        private Item particles;
        private String sound;

        FeedbackBoard(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        @Override
        public void spawnCuttingParticles(ServerLevel level, BlockPos pos, ItemStack stack) {
            particles = stack.getItem();
            super.spawnCuttingParticles(level, pos, stack);
        }

        @Override
        public void playSound(SoundEvent event, float volume, float pitch) {
            sound = event.getLocation().toString();
            super.playSound(event, volume, pitch);
        }
    }

    private static Item item(String id) {
        var key = ResourceLocation.parse(id);
        check(ForgeRegistries.ITEMS.containsKey(key), id);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Mallet test failed: " + message);
    }
}
