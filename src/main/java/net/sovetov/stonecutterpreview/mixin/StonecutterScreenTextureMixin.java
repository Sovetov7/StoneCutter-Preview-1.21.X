package net.sovetov.stonecutterpreview.mixin;

import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(StonecutterScreen.class)
public abstract class StonecutterScreenTextureMixin {

    private static final Identifier CUSTOM_TEXTURE =
            Identifier.of("stonecutter-preview", "textures/stonecutter.png");

    @ModifyArg(
            method = "drawBackground",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"
            ),
            index = 0
    )
    private Identifier modifyStonecutterTexture(Identifier original) {
        return CUSTOM_TEXTURE;
    }
}