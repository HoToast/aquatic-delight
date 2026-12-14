package aquaticdelight.basket;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public final class BasketBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<BasketBlock> CODEC = MapCodec.unit(BasketBlock::new);

    @Override
    protected MapCodec<BasketBlock> codec() {
        return CODEC;
    }

    private static final VoxelShape SHAPE = Shapes.or(box(2, 0, 2, 14, 8, 14),
            box(3, 8, 3, 13, 11, 13), box(4, 11, 4, 12, 14, 12));

    public BasketBlock() {
        super(Properties.of().strength(0.8F, 1.0F).sound(SoundType.BAMBOO_WOOD)
                .noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BasketEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BasketEntity basket) basket.install(stack);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof BasketEntity basket) {
            var storage = basket.storage();
            Baskets.open(server, storage, -1, () -> !basket.isRemoved() && basket.storage() == storage
                    && server.level() == level
                    && level.hasChunkAt(pos) && level.getBlockEntity(pos) == basket
                    && server.distanceToSqr(pos.getCenter()) <= 64);
            if (server.containerMenu instanceof BasketMenu menu && menu.storage == storage) {
                menu.openLid(basket);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        var entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        return List.of(entity instanceof BasketEntity basket ? basket.asItem() : new ItemStack(this));
    }
}
