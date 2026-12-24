package dev.horroreffects.entity;

import dev.horroreffects.HorrorEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HorrorEffects.MOD_ID);

    public static final RegistryObject<EntityType<HorrorNpcEntity>> HORROR_NPC = ENTITY_TYPES.register(
            "horror_npc",
            () -> EntityType.Builder.<HorrorNpcEntity>of(HorrorNpcEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("horror_npc")
    );

    private ModEntities() {}
}
