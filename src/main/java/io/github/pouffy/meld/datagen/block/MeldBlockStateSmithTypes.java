package io.github.pouffy.meld.datagen.block;

import com.sammy.malum.common.block.curiosities.gust_igniter.AbstractGustGizmoBlock;
import io.github.pouffy.meld.common.block.spirit_focus.SpiritFocusBlock;
import io.github.pouffy.meld.datagen.item.MeldItemModelSmithTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import team.lodestar.lodestone.systems.datagen.ItemModelSmithTypes;
import team.lodestar.lodestone.systems.datagen.statesmith.BlockStateSmith;

import static io.github.pouffy.meld.Meld.meldPath;

public class MeldBlockStateSmithTypes {

    @SuppressWarnings("rawtypes")
    public static BlockStateSmith<SpiritFocusBlock> SPIRIT_FOCUS = new BlockStateSmith<>(SpiritFocusBlock.class, MeldItemModelSmithTypes.SPECIAL_BLOCK_ITEM_MODEL, (block, provider) -> {
        String name = provider.getBlockName(block);
        ResourceLocation base = provider.getBlockTexture(name);
        ResourceLocation openBase = provider.getBlockTexture(name + "_open");
        BlockModelBuilder model = provider.models().withExistingParent(name, meldPath("block/spirit_focus/base")).texture("base", base);
        BlockModelBuilder openModel = provider.models().withExistingParent(name + "_open", meldPath("block/spirit_focus/base")).texture("base", openBase);
        provider.getVariantBuilder(block).forAllStates(s -> {
            var direction = s.getValue(SpiritFocusBlock.FACING);
            var isOpen = s.getValue(SpiritFocusBlock.OPEN);
            return ConfiguredModel.builder().modelFile(isOpen ? openModel : model)
                    .rotationX(direction == Direction.DOWN ? 180 : direction.getAxis().isHorizontal() ? 90 : 0)
                    .rotationY(direction.getAxis().isVertical() ? 0 : (((int) direction.toYRot() + 180)) % 360)
                    .build();
        });
    });
}
