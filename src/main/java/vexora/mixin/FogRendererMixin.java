package vexora.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vexora.VexoraClient;
import vexora.modules.AmbianceModule;

/** Applies VEXORA's custom fog to the 1.21.11 fog pipeline. */
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private void vexora$customFogColor(Camera camera, float tickProgress, ClientWorld world,
                                       int viewDistance, float skyDarkness,
                                       CallbackInfoReturnable<Vector4f> cir) {
        AmbianceModule ambiance = VexoraClient.ambiance();
        if (ambiance == null || !ambiance.isEnabled() || !ambiance.fog.value) return;
        int argb = ambiance.activeFogColor();
        Vector4f original = cir.getReturnValue();
        float r = ((argb >> 16) & 255) / 255.0f;
        float g = ((argb >> 8) & 255) / 255.0f;
        float b = (argb & 255) / 255.0f;
        cir.setReturnValue(new Vector4f(r, g, b, original.w));
    }
}

@Mixin(AtmosphericFogModifier.class)
abstract class AtmosphericFogModifierMixin {
    @Inject(method = "applyStartEndModifier", at = @At("RETURN"))
    private void vexora$customFogDensity(FogData data, Camera camera, ClientWorld world,
                                         float tickDelta, RenderTickCounter tickCounter,
                                         CallbackInfo ci) {
        AmbianceModule ambiance = VexoraClient.ambiance();
        if (ambiance == null || !ambiance.isEnabled() || !ambiance.fog.value) return;
        float density = (float) ambiance.fogDensity.value;
        float end = Math.max(24.0f, 256.0f / density);
        data.environmentalStart = end * 0.22f;
        data.environmentalEnd = end;
    }
}
