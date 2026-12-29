package com.srtking11.jujutsu.render;

import com.srtking11.jujutsu.JujutsuMod;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SukunaMarkFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final Identifier MARKS_TEXTURE = Identifier.of(JujutsuMod.MOD_ID, "textures/entity/sukuna_marks.png");

    public SukunaMarkFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        var state = PlayerJujutsuState.get(player.getUuid());
        if (!state.sukunaForm) return;

        var vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(MARKS_TEXTURE));
        this.getContextModel().render(matrices, vc, light, OverlayTexture.DEFAULT_UV);
    }
}
