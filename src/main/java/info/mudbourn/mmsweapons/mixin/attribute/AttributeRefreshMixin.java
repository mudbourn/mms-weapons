package info.mudbourn.mmsweapons.mixin.attribute;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class AttributeRefreshMixin {

    @WrapOperation(
        method = "refreshDirtyAttributes",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Set;iterator()Ljava/util/Iterator;"
        )
    )
    private Iterator<AttributeInstance> mmsWeapons$iterateSnapshot(
        Set<AttributeInstance> dirty,
        Operation<Iterator<AttributeInstance>> original
    ) {
        return dirty.isEmpty()
            ? original.call(dirty)
            : List.copyOf(dirty).iterator();
    }
}
