package ru.babayka.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.babayka.BabaykaMod;
import ru.babayka.registry.ModEntities;

@Mod.EventBusSubscriber(modid = BabaykaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BABAYKA.get(), BabaykaRenderer::new);
    }
    private ClientModEvents() {}
}
