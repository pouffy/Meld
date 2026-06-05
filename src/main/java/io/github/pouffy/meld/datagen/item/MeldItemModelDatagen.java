package io.github.pouffy.meld.datagen.item;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.datagen.item.MalumItemModelSmithTypes;
import io.github.pouffy.meld.Meld;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.lodestone.systems.datagen.itemsmith.ItemModelSmithData;
import team.lodestar.lodestone.systems.datagen.providers.LodestoneItemModelProvider;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static io.github.pouffy.meld.registry.common.item.MeldItems.ITEMS;


public class MeldItemModelDatagen extends LodestoneItemModelProvider {

    public MeldItemModelDatagen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Meld.MELD, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        Set<Supplier<? extends Item>> items = new HashSet<>(ITEMS.getEntries());

        items.removeIf(i -> i.get() instanceof BlockItem);

        ItemModelSmithData data = new ItemModelSmithData(this, items::remove);

        MalumItemModelSmithTypes.SPIRIT_ITEM.act(data, items.stream().filter(i -> i.get() instanceof SpiritShardItem).collect(Collectors.toList()));

        MalumItemModelSmithTypes.GENERATED_ITEM.act(data, items);
    }

    @Override
    public String getName() {
        return "Meld Item Models";
    }
}
