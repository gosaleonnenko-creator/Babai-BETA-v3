package ru.babayka.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import ru.babayka.BabaykaMod;

public final class BabaykaDimension {
    public static final ResourceKey<Level> NIGHTMARE = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(BabaykaMod.MOD_ID, "nightmare_world"));

    private BabaykaDimension() {}
}
