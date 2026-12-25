package ru.babayka.event;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.babayka.BabaykaMod;
import ru.babayka.entity.BabaykaEntity;
import ru.babayka.registry.ModEntities;

@Mod.EventBusSubscriber(modid = BabaykaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBusEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BABAYKA.get(), BabaykaEntity.createAttributes().build());
    }
    private ModBusEvents() {}
}
