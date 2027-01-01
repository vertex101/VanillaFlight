package com.vanillaflight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vanillaflight.VanillaFlight;
import com.vanillaflight.item.CharmTier;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Draws wings on players who wear a charm. Curios skips this when the slot is set to hidden. */
public final class WingsRenderer implements ICurioRenderer {
    /** Opening or folding takes this many ticks. */
    private static final float OPENING_TIME = 6;

    private final Identifier texture;
    private final Map<LivingEntity, Opening> openings = new WeakHashMap<>();
    private WingsModel model;

    public WingsRenderer(CharmTier tier) {
        texture = Identifier.fromNamespaceAndPath(VanillaFlight.MOD_ID, "textures/entity/flight_wings/" + tier.id() + ".png");
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state,
            RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yRotation, float xRotation) {
        if (state.isInvisible || !(parent.getModel() instanceof HumanoidModel<?> humanoid)) {
            return;
        }
        // An elytra has its own wings.
        if (state instanceof HumanoidRenderState wearer && wearer.chestEquipment.has(DataComponents.GLIDER)) {
            return;
        }
        if (model == null) {
            model = new WingsModel(context.bakeLayer(WingsModel.LAYER));
        }
        float open = openings.computeIfAbsent(slotContext.entity(), entity -> new Opening()).update(slotContext.entity(), state.ageInTicks);
        WingsModel.Pose pose = new WingsModel.Pose(open, Mth.sin(state.ageInTicks * 0.35F));

        poseStack.pushPose();
        humanoid.body.translateAndRotate(poseStack);
        collector.submitModel(model, pose, poseStack, texture, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

    /** The game does not tell players whether others are flying, so the wings open for anybody in the air. */
    private static boolean isInAir(LivingEntity entity) {
        return !entity.onGround() && !entity.isInWater() && !entity.isPassenger() && !entity.onClimbable() && !entity.isSleeping();
    }

    private static final class Opening {
        private float open;
        private float lastAge = Float.NaN;

        float update(LivingEntity entity, float age) {
            float target = isInAir(entity) ? 1 : 0;
            open = Float.isNaN(lastAge) ? target : Mth.approach(open, target, Math.max(0, age - lastAge) / OPENING_TIME);
            lastAge = age;
            return open;
        }
    }
}
