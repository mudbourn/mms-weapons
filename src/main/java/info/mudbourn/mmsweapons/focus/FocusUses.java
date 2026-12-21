package info.mudbourn.mmsweapons.focus;

import com.mojang.serialization.Codec;
import info.mudbourn.mmsweapons.WeaponAdvancements;
import info.mudbourn.mmsweapons.downed.Downed;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class FocusUses {

    private static final float LOW_HEALTH = 0.2F;
    private static final int SURVIVE_TICKS = 100;
    private static final Map<UUID, Integer> LAST_STANDS = new ConcurrentHashMap<>();
    private static final AttachmentType<Integer> USES = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(
            "mms_weapons",
            "focus_uses"
        ),
        builder -> builder
            .persistent(Codec.INT)
            .copyOnDeath()
    );

    private FocusUses() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(FocusUses::tick);
    }

    public static void used(ServerPlayer player) {
        int uses = player.getAttachedOrElse(
            USES,
            0
        ) + 1;

        player.setAttached(
            USES,
            uses
        );

        WeaponAdvancements.FOCUS_1.grant(player);

        if (uses >= 50) WeaponAdvancements.FOCUS_50.grant(player);

        if (uses >= 500) WeaponAdvancements.FOCUS_500.grant(player);

        if (player.getHealth() >= player.getMaxHealth() * LOW_HEALTH) return;

        LAST_STANDS.put(
            player.getUUID(),
            player.level().getServer().getTickCount() + SURVIVE_TICKS
        );
    }

    private static void tick(MinecraftServer server) {
        LAST_STANDS.entrySet().removeIf(entry -> {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());

            if (player == null || !player.isAlive() || Downed.is(player)) return true;

            if (server.getTickCount() < entry.getValue()) return false;

            WeaponAdvancements.LAST_STAND.grant(player);

            return true;
        });
    }
}
