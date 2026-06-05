package io.github.pouffy.meld;

import io.github.pouffy.meld.client.MeldMiscModels;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritSources;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTargets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.github.pouffy.meld.registry.common.MeldCreativeTabs.CREATIVE_MODE_TABS;
import static io.github.pouffy.meld.registry.common.block.MeldBlockEntities.BLOCK_ENTITY_TYPES;
import static io.github.pouffy.meld.registry.common.block.MeldBlocks.BLOCKS;
import static io.github.pouffy.meld.registry.common.item.MeldItems.ITEMS;
import static io.github.pouffy.meld.registry.common.magic.MeldSpiritTypes.SPIRIT_TYPES;

@Mod(Meld.MELD)
public class Meld {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MELD = "meld";
    public static final RandomSource RANDOM = RandomSource.create();

    public Meld(IEventBus modEventBus, ModContainer modContainer) {

        BLOCKS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        ITEMS.register(modEventBus);

        CREATIVE_MODE_TABS.register(modEventBus);

        SPIRIT_TYPES.register(modEventBus);
        MeldSpiritSources.SPIRIT_SOURCES.register(modEventBus);
        MeldSpiritTargets.SPIRIT_TARGETS.register(modEventBus);
    }

    public static ResourceLocation meldPath(String path) {
        return ResourceLocation.fromNamespaceAndPath(MELD, path);
    }

    @EventBusSubscriber(modid = MELD, value = Dist.CLIENT)
    public static class ClientOnly {

        @SubscribeEvent
        public static void onModelRegister(ModelEvent.RegisterAdditional evt) {
            var resourceManager = Minecraft.getInstance().getResourceManager();
            MeldMiscModels.INSTANCE.onModelRegister(resourceManager,
                    id -> evt.register(ModelResourceLocation.standalone(id)));
        }
    }
}
