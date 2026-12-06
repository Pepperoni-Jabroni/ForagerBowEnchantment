package pepjebs.forager_bow_ench;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pepjebs.forager_bow_ench.config.ForagerBowEnchantConfig;
import pepjebs.forager_bow_ench.config.ForagerConfigCondition;
import pepjebs.forager_bow_ench.entity.ForagerDeathCloudEntity;
import pepjebs.forager_bow_ench.util.ForagerArrowEntityInterface;

public class ForagerBowEnchantmentMod implements ModInitializer {

    public static final String MOD_ID = "forager_bow_ench";
    public static Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static ForagerBowEnchantConfig CONFIG = null;

    // The enchantment itself is data-driven: data/forager_bow_ench/enchantment/forager.json
    public static final ResourceKey<Enchantment> FORAGER = ResourceKey.create(
            Registries.ENCHANTMENT, id("forager"));

    private static final ResourceKey<EntityType<?>> FORAGER_CLOUD_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, id("forager_cloud"));
    public static final EntityType<ForagerDeathCloudEntity> FORAGER_CLOUD_TYPE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            FORAGER_CLOUD_KEY,
            EntityType.Builder.<ForagerDeathCloudEntity>of(ForagerDeathCloudEntity::new, MobCategory.AMBIENT)
                    .build(FORAGER_CLOUD_KEY)
    );

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        if(FabricLoader.getInstance().isModLoaded("cloth-config")) {
            AutoConfig.register(ForagerBowEnchantConfig.class, JanksonConfigSerializer::new);
            CONFIG = AutoConfig.getConfigHolder(ForagerBowEnchantConfig.class).getConfig();
        }

        // Lets the enchantment tag files check the config (enchanting table / book trades)
        ResourceConditions.register(ForagerConfigCondition.TYPE);

        if (CONFIG == null || CONFIG.isForagerAvailableInEndCities) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                    var forager = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(FORAGER);
                    tableBuilder.withPool(
                            LootPool.lootPool()
                                    .add(LootItem.lootTableItem(Items.ENCHANTED_BOOK).setWeight(7))
                                    .apply(new SetEnchantmentsFunction.Builder()
                                            .withEnchantment(forager, Holder.direct(new UniformGenerator(
                                                    Holder.direct(new ConstantValue(1)),
                                                    Holder.direct(new ConstantValue(2))))))
                    );
                }
            });
        }

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            var sourceEntity = source.getDirectEntity();
            if (ForagerBowEnchantmentMod.shouldLog()) {
                ForagerBowEnchantmentMod.LOGGER.info(
                        "AfterDeath: sourceEntity "+(sourceEntity == null
                                ? "NULL" : sourceEntity.toString()));
            }
            if (!(sourceEntity instanceof ForagerArrowEntityInterface foragerArrow)) {
                if (ForagerBowEnchantmentMod.shouldLog()) {
                    ForagerBowEnchantmentMod.LOGGER.info("AfterDeath: Returning - not ForagerArrowEntityInterface");
                }
                return;
            }
            // If the killing blow was done with a forager enchanted bow
            int foragerLevel = foragerArrow.getForagerLevel();
            if (ForagerBowEnchantmentMod.shouldLog()) {
                ForagerBowEnchantmentMod.LOGGER.info("AfterDeath: foragerLevel "+foragerLevel);
            }
            if (source.getEntity() instanceof LivingEntity attacker && foragerLevel > 0) {
                if (ForagerBowEnchantmentMod.shouldLog()) {
                    ForagerBowEnchantmentMod.LOGGER.info("AfterDeath: Creating death cloud");
                }
                var level = entity.level();
                // Play world sound
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.AMBIENT, 0.75f, 1.0f);
                // Spawn the forager death cloud entity
                var deathCloud = new ForagerDeathCloudEntity(FORAGER_CLOUD_TYPE, level);
                deathCloud.setOwner(attacker);
                deathCloud.setForagerLevel(foragerLevel);
                deathCloud.setPos(entity.position());
                deathCloud.setRadius(1.5F);
                deathCloud.setRadiusOnUse(-0.5F);
                deathCloud.setWaitTime(0);
                deathCloud.setDuration(30);
                // 0xBC00FF, the colour the 1.20 version used
                deathCloud.setCustomParticle(ColorParticleOption.create(
                        ParticleTypes.ENTITY_EFFECT, 0xBC / 255f, 0.0f, 1.0f));
                deathCloud.setRadiusPerTick(-deathCloud.getRadius() / (float)deathCloud.getDuration());
                level.addFreshEntity(deathCloud);
            }
        });
    }

    public static boolean shouldLog() {
        return ForagerBowEnchantmentMod.CONFIG != null
                && ForagerBowEnchantmentMod.CONFIG.enableLifecycleDebugLogging;
    }
}
