package net.sovetov.stonecutterpreview.mixin;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

@Mixin(StonecutterScreen.class)
public abstract class StonecutterScreenMixin {

    private static final List<String> EXCLUDE_SUFFIXES = Arrays.asList(
            "_wall", "_slab", "_stairs", "_fence", "_fence_gate",
            "_pressure_plate", "_button", "_sign", "_door"
    );

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void renderBlockPreview(
            DrawContext context,
            float delta,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        StonecutterScreen screen = (StonecutterScreen) (Object) this;
        StonecutterScreenHandler handler = screen.getScreenHandler();
        HandledScreenAccessor accessor = (HandledScreenAccessor) screen;

        ItemStack output = handler.getSlot(1).getStack();
        if (output.isEmpty() || !(output.getItem() instanceof BlockItem blockItem)) return;

        Block block = blockItem.getBlock();
        String blockId = block.getTranslationKey().replace("block.minecraft.", "");

        for (String suffix : EXCLUDE_SUFFIXES) {
            if (blockId.endsWith(suffix)) return;
        }

        System.out.println("[StonecutterPreview] blockId = " + blockId);

        MinecraftClient client = MinecraftClient.getInstance();
        Function<Identifier, Sprite> atlas =
                client.getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);

        Identifier topId  = Identifier.of("minecraft", "block/" + blockId + "_top");
        Identifier sideId = Identifier.of("minecraft", "block/" + blockId + "_side");
        Identifier baseId = Identifier.of("minecraft", "block/" + blockId);

        Sprite missing = atlas.apply(MissingSprite.getMissingSpriteId());

        Sprite topSprite  = atlas.apply(topId);
        Sprite sideSprite = atlas.apply(sideId);

        if (topSprite == missing) topSprite = atlas.apply(baseId);
        if (sideSprite == missing) sideSprite = atlas.apply(baseId);

        int guiX = accessor.getX();
        int guiY = accessor.getY();
        int slotX = guiX + 143;
        int slotY = guiY + 33;

        context.drawSpriteStretched(RenderPipelines.GUI_TEXTURED, topSprite, slotX - 2, slotY - 27, 20, 20);
        context.drawSpriteStretched(RenderPipelines.GUI_TEXTURED, sideSprite, slotX - 2, slotY + 23, 20, 20);
    }
}
