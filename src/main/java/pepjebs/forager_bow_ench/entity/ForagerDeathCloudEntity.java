package pepjebs.forager_bow_ench.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import pepjebs.forager_bow_ench.ForagerBowEnchantmentMod;

import java.util.Set;

public class ForagerDeathCloudEntity extends AreaEffectCloud {

    // 0: OFF, 1: WITH_ITEMS, 2: WITH_XP, 3: WITH_ALL
    private int foragerLevel = 0;

    public ForagerDeathCloudEntity(EntityType<? extends AreaEffectCloud> entityType, Level level) {
        super(entityType, level);
    }

    public void setForagerLevel(int i) {
        foragerLevel = i;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.foragerLevel == 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        var owner = this.getOwner();
        if (owner == null) {
            return;
        }
        if (this.foragerLevel >= 2) {
            for (var xpOrb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, this.getBoundingBox())) {
                xpOrb.teleportTo(serverLevel, owner.getX(), owner.getY(), owner.getZ(),
                        Set.of(), 0.0f, 0.0f, false);
                serverLevel.playSound(null,
                        owner.getX(), owner.getY(), owner.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS,
                        0.5f, 1.0f);
                if (ForagerBowEnchantmentMod.shouldLog()) {
                    ForagerBowEnchantmentMod.LOGGER.info("ForagerDeathCloudEntity: Teleporting xp orb...");
                }
            }
        }
        if ((this.foragerLevel % 2) == 1) {
            for (var item : serverLevel.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox())) {
                // Skip the ItemEntity if it was already on the ground
                if (item.getAge() > 10) {
                    if (ForagerBowEnchantmentMod.shouldLog()) {
                        ForagerBowEnchantmentMod.LOGGER.info("ForagerDeathCloudEntity: Skipping existing ItemEntity");
                    }
                    continue;
                }
                // We prefer to transfer directly to player inventory because this avoids the situation where the
                // player is moving too fast and the teleported item doesn't get a chance to be picked up
                if (ForagerBowEnchantmentMod.shouldLog()) {
                    ForagerBowEnchantmentMod.LOGGER.info("ForagerDeathCloudEntity: Transferring item...");
                }
                var stack = item.getItem();
                var didInsert = owner instanceof ServerPlayer player && player.getInventory().add(stack);
                if (!didInsert) {
                    owner.spawnAtLocation(serverLevel, stack);
                } else {
                    serverLevel.playSound(null,
                            owner.getX(), owner.getY(), owner.getZ(),
                            SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS,
                            0.5f, 1.0f);
                }
                item.discard();
            }
        }
    }
}
