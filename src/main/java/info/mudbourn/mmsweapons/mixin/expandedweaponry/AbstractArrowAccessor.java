package info.mudbourn.mmsweapons.mixin.expandedweaponry;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {

    @Accessor("baseDamage")
    double mmsWeapons$baseDamage();

    @Accessor("piercingIgnoreEntityIds")
    void mmsWeapons$ignoreEntities(IntOpenHashSet ids);
}
