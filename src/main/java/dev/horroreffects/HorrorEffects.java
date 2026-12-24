package dev.horroreffects;

import dev.horroreffects.entity.ModEntities;
import dev.horroreffects.network.HorrorNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HorrorEffects.MOD_ID)
public final class HorrorEffects {
    public static final String MOD_ID = "horror_effects";

    public HorrorEffects() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        HorrorNetwork.register();
    }
}
