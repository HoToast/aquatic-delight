package aquaticdelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;

import java.util.List;

public final class DriedBonitoItem extends Item {
    public static final int SLICES = 32;

    public DriedBonitoItem() {
        super(new Properties().durability(SLICES).setNoRepair());
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canGrindstoneRepair(ItemStack stack) {
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.aquatic_delight.dried_bonito").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.aquatic_delight.bonito_yield",
                SLICES - stack.getDamageValue(), SLICES).withStyle(ChatFormatting.GOLD));
    }
}
