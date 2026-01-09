package net.sovetov.stonecutterpreview.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.StonecutterScreen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.render.OverlayTexture;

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

        // Верхний превью (сверху)
        renderBlock(context, state, centerX, centerY - 17, 20f, true);

        // Нижний превью (сбоку)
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
        // Сохраняем текущие матрицы
        matrices.push();
        matrices.translate(x, y, 200);
        // Применяем масштаб
        matrices.scale(scale, scale, scale);

        if (isTop) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
        } else {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
        }
        // Получаем текущий стэк матриц
        org.joml.Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();

        // Сохраняем текущую матрицу
        modelViewStack.pushMatrix();

        // Умножаем на нашу матрицу преобразований
        modelViewStack.mul(matrices.peek().getPositionMatrix());

        // Применяем изменения
        RenderSystem.applyModelViewMatrix();

        // Включаем освещение
        DiffuseLighting.enableGuiDepthLighting();
        RenderSystem.enableDepthTest();

        VertexConsumerProvider.Immediate vertexConsumers =
                client.getBufferBuilders().getEntityVertexConsumers();

        int light = 0xF000F0;

        renderer.renderBlockAsEntity(
                state,
                new MatrixStack(),
                vertexConsumers,
                light,
                OverlayTexture.DEFAULT_UV
        );

        vertexConsumers.draw();

        // Восстанавливаем матрицу
        modelViewStack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        // Восстанавливаем состояние
        RenderSystem.disableDepthTest();
        // Явно сбрасываем освещение
        DiffuseLighting.disableGuiDepthLighting();
        DiffuseLighting.enableGuiDepthLighting();

        matrices.pop();
    }
}
