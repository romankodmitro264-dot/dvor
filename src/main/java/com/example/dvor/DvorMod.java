package com.example.dvor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.Map;
import java.util.function.Function;

public class DvorMod implements ModInitializer {
    public static final String ID = "dvor";

    private static final ArmorMaterial SPORT = new ArmorMaterial(
            10,
            Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3, ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1),
            12,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_LEATHER_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, id("sport")));

    public static Item HAT, JACKET, PANTS, SEEDS;
    public static Block BENCH, TURNIK;

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ID, name);
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(
                BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion().setId(key)));
        item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    public static EntityType<Patsan> SVOI, CHUZHIE;
    public static Item BAT, PIPE, SVOI_EGG, CHUZHIE_EGG;

    private static EntityType<Patsan> mob(String name, boolean enemy) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(name));
        EntityType<Patsan> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                EntityType.Builder.<Patsan>of((t, level) -> new Patsan(t, level, enemy), MobCategory.CREATURE)
                        .sized(0.6F, 1.95F).build(key));
        FabricDefaultAttributeRegistry.register(type, Patsan.attributes());
        return type;
    }

    @Override
    public void onInitialize() {
        SVOI = mob("svoi", false);
        CHUZHIE = mob("chuzhie", true);
        BAT = item("bat", Item::new, new Item.Properties().sword(ToolMaterial.WOOD, 4.0F, -2.4F));
        PIPE = item("pipe", Item::new, new Item.Properties().sword(ToolMaterial.IRON, 4.0F, -2.8F));
        SVOI_EGG = item("svoi_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SVOI));
        CHUZHIE_EGG = item("chuzhie_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(CHUZHIE));

        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.CREATURE, SVOI, 5, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.CREATURE, CHUZHIE, 5, 1, 3);

        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
                Commands.literal("dvor").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    YardMap.build(ctx.getSource().getLevel(), player.blockPosition());
                    ctx.getSource().sendSuccess(() -> Component.literal("Двор построен"), false);
                    return 1;
                })));

        // Уважение: растёт за чужих, падает за своих
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof Patsan patsan && source.getEntity() instanceof ServerPlayer player) {
                Scoreboard board = player.level().getServer().getScoreboard();
                Objective goal = board.getObjective("respect");
                if (goal == null) {
                    goal = board.addObjective("respect", ObjectiveCriteria.DUMMY, Component.literal("Уважение"),
                            ObjectiveCriteria.RenderType.INTEGER, false, null);
                    board.setDisplayObjective(DisplaySlot.SIDEBAR, goal);
                }
                board.getOrCreatePlayerScore(player, goal).add(patsan.enemy ? 10 : -25);
            }
        });
        HAT = item("hat", Item::new, new Item.Properties().humanoidArmor(SPORT, ArmorType.HELMET));
        JACKET = item("jacket", Item::new, new Item.Properties().humanoidArmor(SPORT, ArmorType.CHESTPLATE));
        PANTS = item("pants", Item::new, new Item.Properties().humanoidArmor(SPORT, ArmorType.LEGGINGS));
        SEEDS = item("seeds", Item::new, new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));

        BENCH = block("bench", p -> new YardBlock(p, MobEffects.REGENERATION, 200, Block.box(0, 0, 4, 16, 9, 12)));
        TURNIK = block("turnik", p -> new YardBlock(p, MobEffects.STRENGTH, 600, Block.box(0, 0, 6, 16, 16, 10)));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(tab -> {
            tab.accept(HAT);
            tab.accept(JACKET);
            tab.accept(PANTS);
            tab.accept(SEEDS);
            tab.accept(BENCH);
            tab.accept(TURNIK);
            tab.accept(BAT);
            tab.accept(PIPE);
            tab.accept(SVOI_EGG);
            tab.accept(CHUZHIE_EGG);
        });

        // Полный спортивный костюм даёт скорость
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.getItemBySlot(EquipmentSlot.CHEST).is(JACKET)
                        && player.getItemBySlot(EquipmentSlot.LEGS).is(PANTS)) {
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false, true));
                }
            }
        });
    }
}
