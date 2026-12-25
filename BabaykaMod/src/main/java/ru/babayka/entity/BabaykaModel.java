package ru.babayka.entity;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import ru.babayka.BabaykaMod;

public class BabaykaModel extends GeoModel<BabaykaEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(BabaykaMod.MOD_ID, "geo/babayka.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(BabaykaMod.MOD_ID, "textures/entity/babayka.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(BabaykaMod.MOD_ID, "animations/babayka.animation.json");

    @Override public ResourceLocation getModelResource(BabaykaEntity entity) { return MODEL; }
    @Override public ResourceLocation getTextureResource(BabaykaEntity entity) { return TEXTURE; }
    @Override public ResourceLocation getAnimationResource(BabaykaEntity entity) { return ANIMATION; }
}
