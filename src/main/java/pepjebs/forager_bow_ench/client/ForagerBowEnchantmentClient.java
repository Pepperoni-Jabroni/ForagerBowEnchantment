package pepjebs.forager_bow_ench.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import pepjebs.forager_bow_ench.ForagerBowEnchantmentMod;
import pepjebs.forager_bow_ench.entity.ForagerDeathCloudEntity;
import pepjebs.forager_bow_ench.entity.ForagerDeathCloudEntityRenderer;

public class ForagerBowEnchantmentClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // 26.4: entity renderers live in a client registry, keyed by the entity type's id
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(ForagerBowEnchantmentMod.FORAGER_CLOUD_TYPE),
                (EntityRendererProvider<ForagerDeathCloudEntity>) ForagerDeathCloudEntityRenderer::new);
    }
}
