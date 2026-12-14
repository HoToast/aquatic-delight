package aquaticdelight.smoke;

import aquaticdelight.compat.curios.CuriosCompat;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.UUID;

import static aquaticdelight.compat.curios.CuriosCompat.BACK;
import static aquaticdelight.smoke.CuriosSmoke.check;

/** Loaded only with Curios. Exercise the actual back tag. */
final class EquippedSmoke {
    static void toggleBasket(ServerPlayer player, boolean equip) {
        var slots = CuriosApi.getCuriosInventory(player).resolve().orElseThrow()
                .getStacksHandler(BACK).orElseThrow().getStacks();
        var existing = slots.getStackInSlot(0);
        check(equip ? existing.isEmpty() : existing.is(aquaticdelight.registry.ModItems.FISH_BASKET.get()), "unexpected preview equipment");
        slots.setStackInSlot(0, equip ? new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()) : ItemStack.EMPTY);
    }

    static void run(ServerPlayer player) {
        var inv = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
        var back = inv.getStacksHandler(BACK).orElseThrow();
        var slots = back.getStacks();
        var cosmetic = back.getCosmeticStacks();
        boolean peer = Boolean.getBoolean("aquaticdelight.curiosPeer");
        if (peer) check(back.hasCosmetic(), "peer slot declaration not applied");
        player.getInventory().add(new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()));
        check(!CuriosCompat.isEquipped(player, BACK, aquaticdelight.registry.ModItems.FISH_BASKET.get()), "inventory");
        cosmetic.setStackInSlot(0, new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()));
        check(CuriosCompat.equipped(player).isEmpty(), "cosmetic");
        var basket = new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get());
        check(slots.isItemValid(0, basket), "test tag");
        slots.setStackInSlot(0, basket);
        back.getRenders().set(0, false);
        var worn = CuriosCompat.equipped(player, BACK).get(0);
        check(worn.stack() == slots.getStackInSlot(0) && worn.index() == 0 && worn.slot().equals(BACK)
                && CuriosCompat.equipped(player).size() == 1, "functional stack identity");
        for (var chest : new net.minecraft.world.item.Item[]{Items.IRON_CHESTPLATE, Items.ELYTRA}) {
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
            check(CuriosCompat.isEquipped(player, BACK, aquaticdelight.registry.ModItems.FISH_BASKET.get())
                    && player.getItemBySlot(EquipmentSlot.CHEST).is(chest), "chest coexistence");
        }
        check(CuriosCompat.update(player, worn, stack -> stack.getOrCreateTag().putInt("probe", 7))
                && slots.getStackInSlot(0) == worn.stack()
                && slots.getStackInSlot(0).getTag().getInt("probe") == 7
                && !cosmetic.getStackInSlot(0).hasTag(), "live write");
        slots.setStackInSlot(0, new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()));
        check(!CuriosCompat.update(player, worn, ItemStack::getOrCreateTag)
                && !slots.getStackInSlot(0).hasTag(), "stale equipment");
        var id = UUID.randomUUID();
        back.addTransientModifier(new AttributeModifier(id, "Smoke extra back", 1, AttributeModifier.Operation.ADDITION));
        back.update();
        check(CuriosCompat.slotCount(player, BACK) == 2, "extra slot");
        slots.setStackInSlot(1, new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()));
        var both = CuriosCompat.equipped(player, BACK);
        check(both.size() == 2 && both.get(0).index() == 0 && both.get(1).index() == 1, "multiple slots");
        slots.setStackInSlot(0, ItemStack.EMPTY);
        check(CuriosCompat.equipped(player, BACK).get(0).index() == 1, "sparse slots");
        slots.setStackInSlot(1, ItemStack.EMPTY);
        back.removeModifier(id);
        back.update();
        cosmetic.setStackInSlot(0, ItemStack.EMPTY);
        back.getRenders().set(0, true);
        player.getInventory().clearContent();
        check(CuriosCompat.slotCount(player, BACK) == 1 && CuriosCompat.equipped(player).isEmpty(), "cleanup");
        LogUtils.getLogger().info("CURIOS EQUIPMENT PASS | peer={} cosmetic={} live write, stale guard, chest, 1 -> 2 -> 1",
                peer, back.hasCosmetic());
    }
}
