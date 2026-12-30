package info.mudbourn.mmsweapons.client.focus;

import info.mudbourn.mmsweapons.aerial.AerialGear;
import info.mudbourn.mmsweapons.chainlink.Chainlink;
import info.mudbourn.mmsweapons.focus.Barrage;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.focus.FocusSkill;
import info.mudbourn.mmsweapons.focus.Whirlwind;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import info.mudbourn.mmsweapons.spellengine.SpellEngineBarrage;
import info.mudbourn.mmsweapons.throwable.MmsThrowables;
import info.mudbourn.mmsweapons.throwable.sickle.SickleThrowing;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;

public final class BarrageClient {

    private static ItemStack weapon = ItemStack.EMPTY;
    private static int ticks = -1;
    private static int played;

    private BarrageClient() {
    }

    public static void register() {
        Barrage.setLocalBarrage(player -> {
            weapon = player.getMainHandItem();
            ticks = 0;
            played = 0;
            FocusSkill.execute((Barrage.SWINGS - 1) * Barrage.SWING_GAP_TICKS + (int) Barrage.SWING_LENGTH);
        });
        ClientTickEvents.END_CLIENT_TICK.register(BarrageClient::tick);
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            Component tag = skillTag(stack);
            if (tag != null) {
                lines.add(tag);
            }
        });
    }

    private static Component skillTag(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (Chainlink.throwable(stack)) {
            return Component.translatable("tooltip.mms_weapons.chain_throw").withStyle(ChatFormatting.GRAY);
        }
        if (Whirlwind.guardWeapon(stack)) {
            return guardTag(stack).append(" - ").append(focusTag(stack, "spell.mms_weapons.whirlwind.name"));
        }
        if (ShieldWeapons.isShield(stack.getItem())) {
            return guardTag(stack).append(" - ").append(focusTag(stack, "spell.mms_weapons.shockwave.name"));
        }
        if (stack.has(DataComponents.BLOCKS_ATTACKS)) {
            return guardTag(stack);
        }
        if (stack.is(MmsThrowables.THROWABLE_WEAPONS) || SickleThrowing.isSickle(stack) || stack.is(Items.TRIDENT) || stack.is(Items.MACE)) {
            return Component.translatable("tooltip.mms_weapons.throwable").withStyle(ChatFormatting.GRAY);
        }
        if (Focus.builds(stack)) {
            if (ownAttack(stack)) {
                return Component.translatable("tooltip.mms_weapons.own_focus", (int) Focus.focus(stack), (int) Focus.MAX_FOCUS).withStyle(focusColor(stack));
            }
            String skill = Focus.spellFocus(stack) ? "spell.mms_weapons.empower.name"
                : AerialGear.isHeavy(stack.getItem()) ? "spell.mms_weapons.shockwave.name" : "spell.mms_weapons.barrage.name";
            return focusTag(stack, skill);
        }
        return null;
    }

    private static MutableComponent focusTag(ItemStack stack, String skill) {
        return Component.translatable(
            "tooltip.mms_weapons.focus",
            Component.translatable(skill),
            (int) Focus.focus(stack),
            (int) Focus.MAX_FOCUS
        ).withStyle(focusColor(stack));
    }

    private static ChatFormatting focusColor(ItemStack stack) {
        return Focus.focused(stack) ? ChatFormatting.DARK_RED : ChatFormatting.GRAY;
    }

    private static boolean ownAttack(ItemStack stack) {
        SpellContainer container = stack.get(SpellDataComponents.SPELL_CONTAINER);

        return container != null && !Focus.spellFocus(stack) && !container.spell_ids().contains(SpellEngineBarrage.SPELL_ID);
    }

    private static MutableComponent guardTag(ItemStack stack) {
        BlocksAttacks guard = stack.get(DataComponents.BLOCKS_ATTACKS);

        boolean whole = guard != null && guard.damageReductions().stream().allMatch(reduction -> reduction.factor() >= 1.0F);

        return Component.translatable("tooltip.mms_weapons.parry").withStyle(ChatFormatting.GRAY).append(" - ")
            .append(Component.translatable(whole ? "tooltip.mms_weapons.damage_blocking" : "tooltip.mms_weapons.damage_absorbing")
                .withStyle(ChatFormatting.GRAY));
    }

    private static void tick(Minecraft client) {
        if (ticks < 0) {
            return;
        }
        if (client.player == null || !ItemStack.isSameItem(client.player.getMainHandItem(), weapon)) {
            ticks = -1;
            return;
        }
        while (played < Barrage.SWINGS && ticks >= played * Barrage.SWING_GAP_TICKS) {
            if (client.player instanceof PlayerAttackAnimatable animatable) {
                animatable.playAttackAnimation(Barrage.animation(weapon, played), Barrage.hand(weapon), Barrage.SWING_LENGTH, Barrage.SWING_UPSWING);
            }
            played++;
        }
        ticks = played >= Barrage.SWINGS ? -1 : ticks + 1;
    }
}
