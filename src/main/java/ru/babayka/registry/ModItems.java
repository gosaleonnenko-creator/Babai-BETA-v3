package ru.babayka.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.babayka.BabaykaMod;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BabaykaMod.MOD_ID);

    public static final RegistryObject<Item> EXIT_DOOR = ITEMS.register("exit_door",
            () -> new BlockItem(ModBlocks.EXIT_DOOR.get(), new Item.Properties()));

    private ModItems() {}
}
