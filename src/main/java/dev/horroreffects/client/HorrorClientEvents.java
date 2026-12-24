package dev.horroreffects.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.horroreffects.HorrorEffects;
import dev.horroreffects.client.render.HorrorNpcRenderer;
import dev.horroreffects.entity.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = HorrorEffects.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HorrorClientEvents {
    private static final ResourceLocation VIGNETTE = new ResourceLocation(
            HorrorEffects.MOD_ID, "textures/gui/vignette.png");

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HORROR_NPC.get(), HorrorNpcRenderer::new);
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("horror_vignette", (gui, graphics, partialTick, screenWidth, screenHeight) -> {
            float alpha = ClientSceneController.getVignetteAlpha();
            if (alpha <= 0.001F) return;

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
            graphics.blit(VIGNETTE, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, 256, 256);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        });
    }

    private HorrorClientEvents() {}
}
