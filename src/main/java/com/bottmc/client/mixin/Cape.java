package com.bottmc.client.mixin;
import com.bottmc.client.Capes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// your own cape only, on your own screen
@Mixin(AvatarRenderer.class)
public class Cape {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"), require = 0)
    private void bott$cape(Avatar e, AvatarRenderState state, float t, CallbackInfo ci) {
        if (Capes.chosen == 0 || e != Minecraft.getInstance().player) return;
        var cape = new ClientAsset.ResourceTexture(Capes.frame());
        PlayerSkin s = state.skin;
        state.skin = new PlayerSkin(s.body(), cape, cape, s.model(), s.secure());
        state.showCape = true;
    }
}
