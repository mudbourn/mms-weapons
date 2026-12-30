package info.mudbourn.mmsweapons.spellengine;

import info.mudbourn.mmsweapons.aerial.AerialGear;
import info.mudbourn.mmsweapons.focus.Barrage;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.focus.FocusStun;
import info.mudbourn.mmsweapons.focus.Whirlwind;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.internals.casting.SpellCast;

public final class SpellEngineBarrage {

    public static final Identifier SPELL = Identifier.fromNamespaceAndPath("mms_weapons", "barrage");
    public static final String SPELL_ID = SPELL.toString();
    public static final Identifier SHOCKWAVE = Identifier.fromNamespaceAndPath("mms_weapons", "shockwave");
    public static final String SHOCKWAVE_ID = SHOCKWAVE.toString();
    public static final Identifier WHIRLWIND = Identifier.fromNamespaceAndPath("mms_weapons", "whirlwind");
    public static final String WHIRLWIND_ID = WHIRLWIND.toString();

    private SpellEngineBarrage() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(StartPayload.TYPE, StartPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WhirlwindPayload.TYPE, WhirlwindPayload.CODEC);
        Whirlwind.register();
        SpellHandlers.registerCustomDelivery(WHIRLWIND, (level, spell, caster, targets, context, position) -> {
            if (!(caster instanceof ServerPlayer player) || !ready(player.getMainHandItem())
                || !Whirlwind.guardWeapon(player.getMainHandItem())) {
                return false;
            }
            Whirlwind.start(player, player.getMainHandItem());
            ServerPlayNetworking.send(player, new WhirlwindPayload());
            return true;
        });
        SpellHandlers.registerCustomDelivery(SPELL, (level, spell, caster, targets, context, position) -> {
            if (!(caster instanceof ServerPlayer player) || !ready(player.getMainHandItem())) {
                return false;
            }
            Barrage.start(player, player.getMainHandItem());
            ServerPlayNetworking.send(player, new StartPayload());
            return true;
        });
        SpellHandlers.registerCustomDelivery(SHOCKWAVE, (level, spell, caster, targets, context, position) -> {
            if (!(caster instanceof ServerPlayer player)) {
                return false;
            }

            ItemStack source = shockwaveSource(player);

            if (source.isEmpty()) {
                return false;
            }

            FocusStun.unleash(
                player,
                source
            );

            return true;
        });
        SpellEvents.CASTING_ATTEMPT.PRE.register(args -> {
            boolean uncharged = args.spell().is(SHOCKWAVE)
                ? shockwaveSource(args.caster()).isEmpty()
                : (args.spell().is(SPELL) || args.spell().is(WHIRLWIND)) && !ready(args.caster().getMainHandItem());

            if (uncharged) {
                return SpellCast.Attempt.failOnCooldown(new SpellCast.Attempt.OnCooldownInfo());
            }
            return null;
        });
    }

    private static boolean ready(ItemStack stack) {
        return Focus.focused(stack) && Focus.builds(stack);
    }

    private static ItemStack shockwaveSource(LivingEntity caster) {
        ItemStack main = caster.getMainHandItem();

        return ready(main) && hasShockwave(main) ? main : ItemStack.EMPTY;
    }

    private static boolean hasShockwave(ItemStack stack) {
        return ShieldWeapons.isShield(stack.getItem())
            || AerialGear.isHeavy(stack.getItem()) && !Whirlwind.guardWeapon(stack);
    }

    public record StartPayload() implements CustomPacketPayload {
        public static final Type<StartPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("mms_weapons", "start_barrage"));
        public static final StreamCodec<ByteBuf, StartPayload> CODEC = StreamCodec.unit(new StartPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record WhirlwindPayload() implements CustomPacketPayload {
        public static final Type<WhirlwindPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("mms_weapons", "start_whirlwind"));
        public static final StreamCodec<ByteBuf, WhirlwindPayload> CODEC = StreamCodec.unit(new WhirlwindPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
