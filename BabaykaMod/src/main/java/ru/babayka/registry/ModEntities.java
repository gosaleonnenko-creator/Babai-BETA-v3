package ru.babayka.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.babayka.BabaykaMod;
import ru.babayka.entity.BabaykaEntity;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BabaykaMod.MOD_ID);

    public static final RegistryObject<EntityType<BabaykaEntity>> BABAYKA = ENTITY_TYPES.register("babayka",
            () -> EntityType.Builder.of(BabaykaEntity::new, MobCategory.MONSTER)
                    .sized(0.72F, 2.2F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("babayka:babayka"));

    private ModEntities() {}
}
