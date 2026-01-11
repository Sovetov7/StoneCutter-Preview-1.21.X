package net.sovetov.stonecutterpreview.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterScreen.class)
public abstract class StonecutterScreenMixin {

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void renderPreviews(
            DrawContext context,
            float delta,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        StonecutterScreen screen = (StonecutterScreen) (Object) this;
        HandledScreenAccessor accessor = (HandledScreenAccessor) screen;

        ItemStack output = screen.getScreenHandler().getSlot(1).getStack();
        if (output.isEmpty() || !(output.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        BlockState state = blockItem.getBlock().getDefaultState();
        if (state.isAir()) {
            return;
        }
        int guiX = accessor.getX();
        int guiY = accessor.getY();

        // Центр output-слота
        int centerX = guiX + 116 + 25;
        int centerY = guiY + 35 + 8;

        // Сохраняем текущие настройки рендера
        MatrixStack matrices = context.getMatrices();
        matrices.push();

        renderBlock(context, state, centerX, centerY - 37, 20f, true);
        renderBlock(context, state, centerX, centerY + 33, 20f, false);

        matrices.pop();
    }

    private void renderBlock(
            DrawContext context,
            BlockState state,
            int x,
            int y,
            float scale,
            boolean isTop
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        BlockRenderManager renderer = client.getBlockRenderManager();
        MatrixStack matrices = context.getMatrices();

        BlockRenderManager brm = client.getBlockRenderManager();

        matrices.push();
        matrices.translate(x, y, 300);
        matrices.scale(scale, scale, scale);

        if (isTop) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(270));
        } else {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
        }
        RenderSystem.enableDepthTest();

        VertexConsumerProvider.Immediate consumers =
                client.getBufferBuilders().getEntityVertexConsumers();

        BakedModel model = brm.getModel(state);

        brm.getModelRenderer().render(
                matrices.peek(),
                consumers.getBuffer(RenderLayers.getBlockLayer(state)),
                state,
                model,
                1.0f, 1.0f, 1.0f,
                LightmapTextureManager.MAX_LIGHT_COORDINATE,
                OverlayTexture.DEFAULT_UV
        );

        consumers.draw();
        RenderSystem.disableDepthTest();

        matrices.pop();
    }
}
