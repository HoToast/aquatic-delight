package aquaticdelight.basket.client;

import aquaticdelight.AquaticDelight;
import aquaticdelight.basket.BasketBlock;
import aquaticdelight.basket.BasketEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class BasketLidRenderer implements BlockEntityRenderer<BasketEntity> {
    public static final ModelResourceLocation MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, "block/fish_basket_lid"));

    @Override
    public AABB getRenderBoundingBox(BasketEntity basket) {
        return new AABB(basket.getBlockPos()).expandTowards(0, 0.625, 0);
    }

    @Override
    public void render(BasketEntity basket, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        var state = basket.getBlockState();
        pose.pushPose();
        // Match the JSON blockstate rotation, then hinge around the back edge on the strap side.
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(BasketBlock.FACING).toYRot()));
        pose.translate(-0.5, 0, -0.5);
        pose.translate(0, 15 / 16.0, 13 / 16.0);
        pose.mulPose(Axis.XP.rotationDegrees(90 * basket.lidOpenness(partialTick)));
        pose.translate(0, -15 / 16.0, -13 / 16.0);
        renderLid(state, pose, buffers, light, overlay);
        pose.popPose();
    }

    public static void renderLid(BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var game = Minecraft.getInstance();
        var lid = game.getModelManager().getModel(MODEL);
        game.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()),
                state, lid, 1, 1, 1, light, overlay, ModelData.EMPTY, null);
    }
}
