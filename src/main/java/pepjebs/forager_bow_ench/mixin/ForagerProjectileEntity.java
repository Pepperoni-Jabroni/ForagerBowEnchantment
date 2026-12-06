package pepjebs.forager_bow_ench.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pepjebs.forager_bow_ench.ForagerBowEnchantmentMod;
import pepjebs.forager_bow_ench.util.ForagerArrowEntityInterface;

@Mixin(Projectile.class)
public class ForagerProjectileEntity implements ForagerArrowEntityInterface {

    // 0: OFF, 1: WITH_ITEMS, 2: WITH_XP, 3: WITH_ALL
    @Unique
    private int isForagerSourcedLevel = 0;

    @Override
    public int getForagerLevel() {
        return isForagerSourcedLevel;
    }

    @Override
    public void setForagerLevel(int i) {
        isForagerSourcedLevel = i;
    }

    @Inject(method = "shootFromRotation", at = @At("HEAD"))
    private void setProjEntityForagerAttr(
            Entity shooter,
            float xRot,
            float yRot,
            float zRot,
            float velocity,
            float inaccuracy,
            CallbackInfo ci
    ) {
        if (ForagerBowEnchantmentMod.shouldLog()) {
            ForagerBowEnchantmentMod.LOGGER.info("Projectile: Called Projectile.shootFromRotation");
        }
        if (!(shooter instanceof LivingEntity livingShooter)) {
            return;
        }
        int enchantLevel = getForagerEnchantLevel(livingShooter.getMainHandItem());
        if (enchantLevel == 0) {
            enchantLevel = getForagerEnchantLevel(livingShooter.getOffhandItem());
        }
        if (enchantLevel > 0) {
            int foragerLevel = getForagerLevelForEnchLevel(enchantLevel);
            if (ForagerBowEnchantmentMod.shouldLog()) {
                ForagerBowEnchantmentMod.LOGGER.info(
                        "Projectile: enchantLevel "+enchantLevel+" foragerLevel "+foragerLevel);
            }
            setForagerLevel(foragerLevel);
        }
    }

    @Unique
    private static int getForagerEnchantLevel(ItemStack stack) {
        for (var entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(ForagerBowEnchantmentMod.FORAGER)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    @Unique
    private static int getForagerLevelForEnchLevel(int enchantLevel) {
        if (enchantLevel == 1) {
            if (ForagerBowEnchantmentMod.CONFIG == null || ForagerBowEnchantmentMod.CONFIG.doExperienceAsLevelOne) {
                // 2: WITH_XP
                return 2;
            } else {
                // 1: WITH_ITEMS
                return 1;
            }
        }
        // 3: WITH_ALL
        return 3;
    }
}
