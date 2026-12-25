package ru.babayka.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import ru.babayka.entity.BabaykaEntity;
import ru.babayka.entity.BabaykaModel;

public class BabaykaRenderer extends GeoEntityRenderer<BabaykaEntity> {
    public BabaykaRenderer(EntityRendererProvider.Context context) {
        super(context, new BabaykaModel());
        this.shadowRadius = 0.32F;
    }
}
