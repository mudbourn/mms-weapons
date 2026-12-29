package info.mudbourn.mmsweapons.client.magic;

import com.mojang.blaze3d.vertex.PoseStack;

import info.mudbourn.mmsweapons.magic.MagicLightningEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public final class MagicLightningRenderer extends EntityRenderer<MagicLightningEntity, LightningBoltRenderState> {

    private final LightningBoltRenderer bolt;

    public MagicLightningRenderer(EntityRendererProvider.Context context) {
        super(context);

        this.bolt = new LightningBoltRenderer(context);
    }

    @Override
    public LightningBoltRenderState createRenderState() {
        return new LightningBoltRenderState();
    }

    @Override
    public void extractRenderState(
            MagicLightningEntity entity,
            LightningBoltRenderState state,
            float partialTick) {
        super.extractRenderState(
                entity,
                state,
                partialTick);

        state.seed = entity.seed;
    }

    @Override
    public void submit(
            LightningBoltRenderState state,
            PoseStack poses,
            SubmitNodeCollector collector,
            CameraRenderState camera) {
        bolt.submit(
                state,
                poses,
                collector,
                camera);
    }
}
