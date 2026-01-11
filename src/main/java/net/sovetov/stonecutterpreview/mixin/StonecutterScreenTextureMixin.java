package net.sovetov.stonecutterpreview.mixin;

import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterScreen.class)
public abstract class StonecutterScreenTextureMixin {

    @Shadow
    @Final
    @Mutable
    private static Identifier TEXTURE;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void replaceTexture(CallbackInfo ci) {
        TEXTURE = Identifier.of(
                "stonecutter-preview",
                "textures/stonecutter.png"
        );
    }
}