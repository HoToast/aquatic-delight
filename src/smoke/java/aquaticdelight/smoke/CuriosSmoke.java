package aquaticdelight.smoke;

import aquaticdelight.compat.curios.CuriosCompat;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.UUID;

import static aquaticdelight.compat.curios.CuriosCompat.BACK;

final class CuriosSmoke {
    static void checkPlayer(Player player) {
        boolean expected = Boolean.getBoolean("aquaticdelight.expectCurios");
        check(CuriosCompat.isLoaded() == expected, "wrong runtime classpath");
        check(CuriosCompat.slotCount(player, BACK) == (expected ? 1 : 0), "default back count "
                + CuriosCompat.slotCount(player, BACK));
        check(CuriosCompat.slotCount(player, "missing_slot") == 0
                && CuriosCompat.equipped(player, "missing_slot").isEmpty(), "missing slot");
        if (!expected) {
            check(CuriosCompat.equipped(player).isEmpty() && CuriosCompat.equipped(player, BACK).isEmpty()
                    && !CuriosCompat.isEquipped(player, BACK, aquaticdelight.registry.ModItems.FISH_BASKET.get()), "fallback");
        }
        LogUtils.getLogger().info("CURIOS {} PASS | enabled={} back={}", player.level().isClientSide ? "CLIENT" : "SERVER",
                expected, CuriosCompat.slotCount(player, BACK));
    }

    static void run(ServerLevel level) {
        var player = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("92e5c7b2-76bd-481b-91ee-73e9ee61b6ef"), "CuriosQA"));
        checkPlayer(player);
        if (CuriosCompat.isLoaded()) {
            EquippedSmoke.run(player);
        } else {
            var absent = new CuriosCompat.Equipped(BACK, 0, new ItemStack(aquaticdelight.registry.ModItems.FISH_BASKET.get()));
            check(!CuriosCompat.update(player, absent, stack -> { throw new AssertionError(); }), "disabled write");
        }
    }

    static void check(boolean ok, String reason) {
        if (!ok) throw new IllegalStateException("Curios smoke failed: " + reason);
    }
}
