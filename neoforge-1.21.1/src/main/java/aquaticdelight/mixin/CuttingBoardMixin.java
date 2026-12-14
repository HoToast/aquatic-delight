package aquaticdelight.mixin;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import java.util.List;
import java.util.ArrayList;
import aquaticdelight.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

@Mixin(value = CuttingBoardBlockEntity.class, remap = false)
abstract class CuttingBoardMixin {
    @Unique
    private static final ResourceLocation aquaticDelight$bonito =
            ResourceLocation.parse("aquatic_delight:cutting/dried_bonito");

    // FD 1.3.4 has already matched both the ingredient and the knife here.
    @Inject(method = "lambda$processStoredItemUsingTool$2", at = @At("HEAD"), cancellable = true)
    private void aquaticDelight$beginSlice(ItemStack tool, Player player, RecipeHolder<CuttingBoardRecipe> recipe, CallbackInfo ci) {
        if (!recipe.id().equals(aquaticDelight$bonito)) return;
        var board = (CuttingBoardBlockEntity) (Object) this;
        var input = board.getStoredItem();
        if (board.getLevel() == null || board.getLevel().isClientSide || board.isRemoved()
                || !input.is(ModItems.DRIED_BONITO.get()) || input.getCount() != 1
                || input.getDamageValue() >= input.getMaxDamage()) {
            ci.cancel();
            return;
        }
        // Debit before spawning drops. Never roll Unbreaking on the ingredient.
        input.setDamageValue(input.getDamageValue() + 1);
    }

    // Only intercept FD's processing extraction, never pickup, break drops or hopper access.
    @Redirect(method = "lambda$processStoredItemUsingTool$2", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/items/ItemStackHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack aquaticDelight$finishSlice(ItemStackHandler inventory, int slot, int amount, boolean simulate,
                                                ItemStack tool, Player player, RecipeHolder<CuttingBoardRecipe> recipe) {
        if (recipe.id().equals(aquaticDelight$bonito)) {
            var input = inventory.getStackInSlot(slot);
            if (!input.is(ModItems.DRIED_BONITO.get())) return ItemStack.EMPTY;
            if (input.getDamageValue() < input.getMaxDamage()) {
                // The FD handler calls inventoryChanged(), marking dirty and sending the updated stack.
                inventory.setStackInSlot(slot, input);
                return ItemStack.EMPTY;
            }
        }
        return inventory.extractItem(slot, amount, simulate);
    }

    // FD 1.3.4 on NeoForge rolls every unit separately. These side products roll once per bundle.
    @Redirect(method = "lambda$processStoredItemUsingTool$2", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/crafting/CuttingBoardRecipe;rollResults(Lnet/minecraft/util/RandomSource;ILnet/neoforged/neoforge/items/wrapper/RecipeWrapper;)Ljava/util/List;"))
    private List<ItemStack> aquaticDelight$rollBundle(CuttingBoardRecipe recipe, RandomSource rng, int fortune,
            RecipeWrapper input, ItemStack tool, Player player, RecipeHolder<CuttingBoardRecipe> holder) {
        if (!holder.id().getNamespace().equals("aquatic_delight")) return recipe.rollResults(rng, fortune, input);
        var bonus = switch (holder.id().getPath()) {
            case "cutting/raw_swimming_crab", "cutting/raw_brown_crab" -> ModItems.CRAB_ROE.get();
            case "cutting/raw_cuttlefish" -> aquaticexpansion.registry.ModItems.CUTTLEBONE.get();
            default -> null;
        };
        if (bonus == null) return recipe.rollResults(rng, fortune, input);
        List<ItemStack> drops = new ArrayList<>();
        for (var result : recipe.getRollableResults()) {
            if (result.stack().is(bonus)) {
                if (rng.nextFloat() < result.chance()) drops.add(result.stack().copy());
            } else {
                var stack = result.rollOutput(rng, fortune);
                if (!stack.isEmpty()) drops.add(stack);
            }
        }
        return drops;
    }
}
