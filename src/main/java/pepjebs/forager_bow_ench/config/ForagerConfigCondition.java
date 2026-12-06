package pepjebs.forager_bow_ench.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;
import pepjebs.forager_bow_ench.ForagerBowEnchantmentMod;

/**
 * Data pack load condition that reads the mod config, so the enchantment tag files
 * (enchanting table, book trades) only include Forager when the config allows it.
 */
public record ForagerConfigCondition(String option) implements ResourceCondition {

    public static final MapCodec<ForagerConfigCondition> CODEC =
            Codec.STRING.fieldOf("option").xmap(ForagerConfigCondition::new, ForagerConfigCondition::option);
    public static final ResourceConditionType<ForagerConfigCondition> TYPE =
            ResourceConditionType.create(ForagerBowEnchantmentMod.id("config_enabled"), CODEC);

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(@Nullable RegistryOps.RegistryInfoLookup registryInfo) {
        var config = ForagerBowEnchantmentMod.CONFIG;
        if (config == null) {
            return false;
        }
        return switch (option) {
            case "enchanting_table" -> config.isForagerAvailableForRandomSelection;
            case "book_trades" -> config.isForagerAvailableForEnchantedBookOffer;
            default -> false;
        };
    }
}
