package info.mudbourn.mmsweapons.client.mixin.spellengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.client.gui.SpellTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lists weapon skills such as barrage, cleave, smash and throw under "Skills:"
 * and real magic under "Spells:", in two sections when an item has both.
 */
@Mixin(value = SpellTooltip.class, remap = false)
public abstract class SkillSectionMixin {

    private static final String SKILLS_KEY = "spell.tooltip.container.list.archery";
    private static final String SPELLS_KEY = "spell.tooltip.container.list.spell";

    @WrapOperation(
        method = "getSpellInfo",
        at = @At(
            value = "INVOKE",
            target = "Lnet/spell_engine/client/gui/SpellTooltip;addSpellSection(Ljava/util/ArrayList;ILnet/minecraft/network/chat/Component;Ljava/util/List;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Z)V",
            ordinal = 0
        )
    )
    private static void mms$splitSkills(
        ArrayList<Component> lines,
        int indent,
        Component header,
        List<Holder<Spell>> spells,
        Player player,
        ItemStack stack,
        boolean details,
        Operation<Void> original
    ) {
        List<Holder<Spell>> skills = spells.stream().filter(spell -> !magic(spell)).toList();
        List<Holder<Spell>> magic = spells.stream().filter(SkillSectionMixin::magic).toList();

        if (!skills.isEmpty()) {
            original.call(lines, indent, header == null ? null : retitle(header, SKILLS_KEY), skills, player, stack, details);
        }
        if (!magic.isEmpty()) {
            original.call(lines, indent, header == null ? null : retitle(header, SPELLS_KEY), magic, player, stack, details);
        }
    }

    private static boolean magic(Holder<Spell> spell) {
        return spell.value().school != null && spell.value().school.isMagicArchetype();
    }

    private static Component retitle(Component header, String key) {
        MutableComponent title = Component.translatable(key);

        header.getSiblings().forEach(title::append);

        return title.withStyle(header.getStyle());
    }
}
