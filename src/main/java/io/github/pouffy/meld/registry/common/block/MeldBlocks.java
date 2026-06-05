package io.github.pouffy.meld.registry.common.block;

import com.sammy.malum.common.block.storage.stand.ItemStandBlock;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import com.sammy.malum.registry.common.block.MalumBlockProperties;
import io.github.pouffy.meld.common.block.spirit_focus.SpiritFocusBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static io.github.pouffy.meld.Meld.MELD;


public class MeldBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, MELD);


    public static final DeferredHolder<Block, Block> SPIRIT_FOCUS = BLOCKS.register("spirit_focus", () -> new SpiritFocusBlock<>(MalumBlockProperties.GUST_TECH().noOcclusion()).setBlockEntity(MeldBlockEntities.SPIRIT_FOCUS));

}
