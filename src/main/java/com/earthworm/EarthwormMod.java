package com.earthworm;

import com.earthworm.entity.EarthwormEntity;
import com.earthworm.item.WormPickaxeItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EarthwormMod implements ModInitializer {
    public static final String MOD_ID = "earthworm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<EarthwormEntity> EARTHWORM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "earthworm"),
            EntityType.Builder.create(EarthwormEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.5f, 0.3f)
                    .build()
    );

    public static final Item EARTHWORM_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "earthworm_spawn_egg"),
            new SpawnEggItem(EARTHWORM, 0xAF8773, 0xFFA500, new Item.Settings())
    );

    public static final Item WORM_HIDE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "worm_hide"),
            new Item(new Item.Settings())
    );

    public static final Item WORM_PICKAXE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "worm_pickaxe"),
            new WormPickaxeItem(new Item.Settings())
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Earthworm Mod initialized!");
        FabricDefaultAttributeRegistry.register(EARTHWORM, EarthwormEntity.createAttributes());
        
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(content -> {
            content.add(EARTHWORM_SPAWN_EGG);
        });
        
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(content -> {
            content.add(WORM_HIDE);
        });
        
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
            content.add(WORM_PICKAXE);
        });
    }
}
