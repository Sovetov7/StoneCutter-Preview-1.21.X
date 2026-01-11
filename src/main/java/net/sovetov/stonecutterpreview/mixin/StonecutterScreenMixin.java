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
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterScreen.class)
public abstract class StonecutterScreenMixin {

    @Unique
    private BlockState lastValidState;

    @Unique
    private ItemStack lastOutput = ItemStack.EMPTY;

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

        StonecutterScreenHandler handler = (StonecutterScreenHandler) screen.getScreenHandler();

        ItemStack input = handler.getSlot(0).getStack();
        ItemStack output = handler.getSlot(1).getStack();

        int selectedRecipe = handler.getSelectedRecipe();

        if (input.isEmpty() && output.isEmpty()) {
            lastValidState = null;
            lastOutput = ItemStack.EMPTY;
            return;
        }

        if (!output.isEmpty()) {
            if (output.getItem() instanceof BlockItem blockItem) {
                lastValidState = blockItem.getBlock().getDefaultState();
            }else if(!(output.getItem() instanceof BlockItem)) lastValidState = null;
            lastOutput = output.copy();
        }

        ItemStack displayStack = output;
        if (output.isEmpty() && !input.isEmpty() && selectedRecipe >= 0 && !lastOutput.isEmpty()) {
            displayStack = lastOutput; // визуально показываем кэш
            System.out.println("StonecutterPreview: использован кэшированный output: " + lastOutput);
        }

        if (!displayStack.isEmpty()) {
            int guiX = accessor.getX();
            int guiY = accessor.getY();
            int slotX = guiX + 143;
            int slotY = guiY + 33;

            context.drawItem(displayStack, slotX, slotY);

            if (displayStack.getCount() > 1) {
                String countText = String.valueOf(displayStack.getCount());
                context.getMatrices().push(); // сохраняем матрицу
                context.getMatrices().translate(0, 0, 200);
                context.drawText(
                        MinecraftClient.getInstance().textRenderer,
                        Text.literal(countText),
                        slotX + 17 - MinecraftClient.getInstance().textRenderer.getWidth(countText),
                        slotY + 9,
                        0xFFFFFF,
                        true
                );
            }
        }

        if (lastValidState == null) {
            return;
        }else {
            int guiX = accessor.getX();
            int guiY = accessor.getY();

            int centerX = guiX + 116 + 25;
            int centerY = guiY + 35 + 8;

            renderBlock(context, lastValidState, centerX, centerY - 37, 20f, true);
            renderBlock(context, lastValidState, centerX, centerY + 33, 20f, false);
        }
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
