package io.github.pouffy.meld.registry.common.block;

import io.github.pouffy.meld.client.renderer.block.SpiritFocusRenderer;
import io.github.pouffy.meld.common.block.spirit_focus.SpiritFocusBlock;
import io.github.pouffy.meld.common.block.spirit_focus.SpiritFocusBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static io.github.pouffy.meld.Meld.MELD;

public class MeldBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MELD);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiritFocusBlockEntity>> SPIRIT_FOCUS = BLOCK_ENTITY_TYPES.register("spirit_focus", () -> BlockEntityType.Builder.of(SpiritFocusBlockEntity::new, getBlocks(SpiritFocusBlock.class)).build(null));


    public static Block[] getBlocks(Class<?>... blockClasses) {
        Collection<DeferredHolder<Block, ? extends Block>> blocks = MeldBlocks.BLOCKS.getEntries();
        List<Block> matchingBlocks = new ArrayList<>();
        for (DeferredHolder<Block, ? extends Block> registryObject : blocks) {
            if (registryObject.isBound() && Arrays.stream(blockClasses).anyMatch(b -> b.isInstance(registryObject.get()))) {
                matchingBlocks.add(registryObject.get());
            }
        }
        return matchingBlocks.toArray(new Block[0]);
    }

    @EventBusSubscriber(modid = MELD, value = Dist.CLIENT)
    public static class ClientOnly {

        @SubscribeEvent
        public static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(SPIRIT_FOCUS.get(), SpiritFocusRenderer::new);
        }
    }
}
