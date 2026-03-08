package com.giantworm;

import com.giantworm.entity.GiantEarthwormEntity;
import com.giantworm.item.WormPickaxeItem;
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

public class GiantWormMod implements ModInitializer {
    public static final String MOD_ID = "giantworm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<GiantEarthwormEntity> GIANT_EARTHWORM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "giant_earthworm"),
            EntityType.Builder.create(GiantEarthwormEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.5f, 0.3f) // Width, Height - low profile long worm
                    .build()
    );

    // Spawn egg - brown body color, orange eye color
    public static final Item GIANT_EARTHWORM_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "giant_earthworm_spawn_egg"),
            new SpawnEggItem(GIANT_EARTHWORM, 0xAF8773, 0xFFA500, new Item.Settings())
    );

    // Worm Hide - dropped by giant earthworms
    public static final Item WORM_HIDE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "worm_hide"),
            new Item(new Item.Settings())
    );

    // Worm Pickaxe - crafted from worm hide, mines stone faster
    public static final Item WORM_PICKAXE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "worm_pickaxe"),
            new WormPickaxeItem(new Item.Settings())
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Giant Earthworm Mod initialized!");
        FabricDefaultAttributeRegistry.register(GIANT_EARTHWORM, GiantEarthwormEntity.createAttributes());
        
        // Add spawn egg to spawn eggs tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(content -> {
            content.add(GIANT_EARTHWORM_SPAWN_EGG);
        });
        
        // Add worm hide to ingredients tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(content -> {
            content.add(WORM_HIDE);
        });
        
        // Add worm pickaxe to tools tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
            content.add(WORM_PICKAXE);
        });
    }
}
