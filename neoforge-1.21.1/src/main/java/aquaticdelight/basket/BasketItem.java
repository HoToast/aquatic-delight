package aquaticdelight.basket;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public final class BasketItem extends BlockItem {
    public BasketItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) Baskets.openHand(server, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || player.isShiftKeyDown()) return super.useOn(ctx);
        return use(ctx.getLevel(), player, ctx.getHand()).getResult();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("gui.aquatic_delight.basket.controls").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("gui.aquatic_delight.basket." + (BasketStorage.enabled(stack) ? "on" : "off"))
                .withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
    }
}
