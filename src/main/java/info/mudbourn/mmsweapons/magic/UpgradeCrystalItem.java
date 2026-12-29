package info.mudbourn.mmsweapons.magic;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class UpgradeCrystalItem extends Item {

    private final String appliesTo;

    public UpgradeCrystalItem(
            Properties properties,
            String appliesTo) {
        super(properties);

        this.appliesTo = appliesTo;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(Component.translatable("item.armory_rpgs.smithing_template.hint").withStyle(ChatFormatting.GRAY));

        lines.accept(Component.empty());

        lines.accept(Component.translatable("item.minecraft.smithing_template.applies_to").withStyle(ChatFormatting.GRAY));

        lines.accept(CommonComponents.space().append(Component.translatable(appliesTo).withStyle(ChatFormatting.BLUE)));
    }
}
