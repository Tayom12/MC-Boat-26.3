package com.example.neonboat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class NeonBoatMod implements ModInitializer {
    public static final String MOD_ID = "neonboat";

    public static final ResourceKey<EntityType<?>> BOAT_KEY =
        ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "neon_boat"));
    public static final ResourceKey<Item> ITEM_KEY =
        ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "neon_boat"));

    public static final EntityType<NeonBoat> NEON_BOAT = Registry.register(
        BuiltInRegistries.ENTITY_TYPE, BOAT_KEY,
        EntityType.Builder.<NeonBoat>of(NeonBoat::new, MobCategory.MISC)
            .noLootTable()
            .sized(2.8f, 0.7f)
            .eyeHeight(0.6f)
            .clientTrackingRange(10)
            .build(BOAT_KEY));

    public static final Item NEON_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM, ITEM_KEY,
        new BoatItem(NEON_BOAT, new Item.Properties().setId(ITEM_KEY).stacksTo(1)));

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(e -> e.accept(NEON_BOAT_ITEM));
    }
}
