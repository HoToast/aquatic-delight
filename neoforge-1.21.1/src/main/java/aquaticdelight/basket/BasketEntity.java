package aquaticdelight.basket;

import aquaticdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;

/** No Container or item-handler capability. All viewers share one live storage. */
public final class BasketEntity extends BlockEntity {
    private ItemStack basket = new ItemStack(ModItems.FISH_BASKET.get());
    private BasketStorage storage;
    private int viewers;
    private final LidMotion lid = new LidMotion();

    public BasketEntity(BlockPos pos, BlockState state) {
        super(Baskets.ENTITY.get(), pos, state);
    }

    void changeViewers(int delta) {
        boolean wasOpen = viewers > 0;
        viewers += delta;
        if (wasOpen != (viewers > 0) && level != null && !isRemoved()) {
            var state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    // Chunk tracking and live updates send the lid state only, never the stored items.
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.putBoolean("Open", viewers > 0);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        lid.reset(tag.getBoolean("Open"));
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        var tag = packet.getTag();
        if (tag != null && level != null) lid.move(tag.getBoolean("Open"), level.getGameTime());
    }

    public float lidOpenness(float partialTick) {
        return lid.openness(level.getGameTime(), partialTick);
    }

    // Sample game time at render time. Idle baskets need no ticker.
    static final class LidMotion {
        private static final int TICKS = 7;
        private boolean open;
        private long started;
        private float from;

        void reset(boolean open) {
            this.open = open;
            from = open ? 1 : 0;
        }

        void move(boolean target, long tick) {
            if (target == open) return;
            from = progress(tick, 0);
            started = tick;
            open = target;
        }

        private float progress(long tick, float partialTick) {
            float elapsed = Math.max(0, tick - started + partialTick) / TICKS;
            return Mth.clamp(from + (open ? elapsed : -elapsed), 0, 1);
        }

        float openness(long tick, float partialTick) {
            float p = progress(tick, partialTick);
            return p * p * (3 - 2 * p);
        }
    }

    void install(ItemStack input) {
        basket = input.copyWithCount(1);
        basket.remove(DataComponents.BLOCK_ENTITY_DATA);
        storage = null;
        setChanged();
    }

    public ItemStack asItem() {
        return basket.copy();
    }

    public BasketStorage storage() {
        if (storage == null || storage.schema != BasketCatalog.current) {
            storage = new BasketStorage(basket, this::setChanged);
        }
        return storage;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Basket", basket.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        var loaded = ItemStack.parseOptional(registries, tag.getCompound("Basket"));
        if (loaded.is(ModItems.FISH_BASKET.get())) basket = loaded.copyWithCount(1);
        storage = null;
    }
}
