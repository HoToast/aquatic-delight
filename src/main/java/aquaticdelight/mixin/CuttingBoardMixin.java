package aquaticdelight.mixin;

import aquaticdelight.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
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
    private void aquaticDelight$beginSlice(ItemStack tool, Player player, CuttingBoardRecipe recipe, CallbackInfo ci) {
        if (!recipe.getId().equals(aquaticDelight$bonito)) return;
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
            target = "Lnet/minecraftforge/items/ItemStackHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack aquaticDelight$finishSlice(ItemStackHandler inventory, int slot, int amount, boolean simulate,
                                                ItemStack tool, Player player, CuttingBoardRecipe recipe) {
        if (recipe.getId().equals(aquaticDelight$bonito)) {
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
}
