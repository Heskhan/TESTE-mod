package br.vharok.rpg.mixin;

import br.vharok.rpg.ClientAnim;
import br.vharok.rpg.Poses;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Aplica a pose do golpe depois da postura normal; o CPM copia a rotacao destes membros. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void vharok$attack(HumanoidRenderState state, CallbackInfo ci) {
        float[] a = state.getRenderData(ClientAnim.POSE);
        if (a == null) return;
        float[] p = Poses.pose((int) a[0], (int) a[1], a[2]);
        float w = Poses.weight(a[2]);
        rightArm.xRot += (p[0] - rightArm.xRot) * w;
        rightArm.yRot += (p[1] - rightArm.yRot) * w;
        rightArm.zRot += (p[2] - rightArm.zRot) * w;
        leftArm.xRot += (p[3] - leftArm.xRot) * w;
        leftArm.yRot += (p[4] - leftArm.yRot) * w;
        leftArm.zRot += (p[5] - leftArm.zRot) * w;
        body.yRot += p[6] * 0.5f * w;
        if (p[7] != 0 || p[8] != 0 || p[9] != 0) {
            rightLeg.xRot += (p[7] - rightLeg.xRot) * w;
            rightLeg.zRot += (p[8] - rightLeg.zRot) * w;
            leftLeg.xRot += (p[9] - leftLeg.xRot) * w;
        }
    }
}
