package aquaticdelight.compat.curios.client;

import aquaticdelight.basket.client.BasketLidRenderer;
import aquaticdelight.compat.curios.CuriosCompat;
import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class BasketRenderer implements ICurioRenderer {
    public static void register() {
        CuriosRenderers.register(ModItems.FISH_BASKET.get(), BasketRenderer::new);
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slot,
            PoseStack pose, RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light, float limbSwing,
            float limbSwingAmount, float partialTicks, float age, float yaw, float pitch) {
        if (!slot.visible() || !CuriosCompat.BACK.equals(slot.identifier())
                || !(parent.getModel() instanceof HumanoidModel<?> model)) return;
        var chest = slot.entity().getItemBySlot(EquipmentSlot.CHEST);
        pose.pushPose();
        model.body.translateAndRotate(pose);
        pose.translate(0, 0.72, chest.is(Items.ELYTRA) ? 0.54 : chest.isEmpty() ? 0.40 : 0.46);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.scale(0.70F, 0.70F, 0.70F);
        pose.translate(-0.5, 0, -0.5);
        var state = ModBlocks.FISH_BASKET.get().defaultBlockState();
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        BasketLidRenderer.renderLid(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
