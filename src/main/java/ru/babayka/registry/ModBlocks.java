package ru.babayka.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.babayka.BabaykaMod;
import ru.babayka.block.BabaykaExitBlock;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BabaykaMod.MOD_ID);

    public static final RegistryObject<Block> EXIT_DOOR = BLOCKS.register("exit_door",
            () -> new BabaykaExitBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(4.0F, 1200.0F).noOcclusion().lightLevel(state -> 5)));

    private ModBlocks() {}
}
