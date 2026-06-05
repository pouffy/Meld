package io.github.pouffy.meld.datagen.item;

import net.neoforged.neoforge.client.model.generators.ModelFile;
import team.lodestar.lodestone.systems.datagen.ItemModelSmithTypes;
import team.lodestar.lodestone.systems.datagen.itemsmith.ItemModelSmith;

public class MeldItemModelSmithTypes extends ItemModelSmithTypes {

    public static ItemModelSmith SPECIAL_BLOCK_ITEM_MODEL = new ItemModelSmith(((item, provider) -> {
        String name = provider.getItemName(item);
        return provider.getBuilder(name).parent(new ModelFile.UncheckedModelFile(provider.modLoc("block/" + name + "/item")));
    }));
}
