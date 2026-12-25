package ru.babayka;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;
import ru.babayka.network.BabaykaNetwork;
import ru.babayka.registry.ModBlocks;
import ru.babayka.registry.ModEntities;
import ru.babayka.registry.ModItems;
import ru.babayka.registry.ModSounds;

@Mod(BabaykaMod.MOD_ID)
public class BabaykaMod {
    public static final String MOD_ID = "babayka";

    public BabaykaMod() {
        GeckoLib.initialize();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        BabaykaNetwork.register();
    }
}
