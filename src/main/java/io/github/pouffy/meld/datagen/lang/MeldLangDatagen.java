package io.github.pouffy.meld.datagen.lang;

import com.sammy.malum.MalumMod;
import com.sammy.malum.core.systems.registry.SpiritHolder;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import com.sammy.malum.datagen.lang.MalumLangDatagen;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTypes;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.HashSet;

import static io.github.pouffy.meld.registry.common.block.MeldBlocks.BLOCKS;
import static io.github.pouffy.meld.registry.common.item.MeldItems.ITEMS;
import static io.github.pouffy.meld.registry.common.magic.MeldSpiritTypes.SPIRIT_TYPES;


public class MeldLangDatagen extends LanguageProvider {
    public static MeldLangDatagen lang;

    public MeldLangDatagen(PackOutput gen) {
        super(gen, Meld.MELD, "en_us");
        lang = this;
    }

    @Override
    protected void addTranslations() {

        var blocks = new HashSet<>(BLOCKS.getEntries());
        var items = new HashSet<>(ITEMS.getEntries());
        var spirits = new HashSet<>(SPIRIT_TYPES.getEntries());

        blocks.forEach(b -> {
            String name = b.get().getDescriptionId().replaceFirst("block\\.meld\\.", "");
            name = makeProper(DataHelper.toTitleCase(correctItemName(name), "_"));
            add(b.get().getDescriptionId(), name);
        });
        DataHelper.takeAll(items, i -> i.get() instanceof BlockItem && !(i.get() instanceof ItemNameBlockItem));
        items.forEach(i -> {
            String name = i.get().getDescriptionId().replaceFirst("item\\.meld\\.", "");
            name = makeProper(DataHelper.toTitleCase(correctItemName(name), "_"));
            add(i.get().getDescriptionId(), name);
        });

        spirits.forEach(s -> {
            SpiritArcanaType spirit = s.get();
            String name = DataHelper.toTitleCase(spirit.getName(), "_");
            add(spirit.getCountedKey(), "%1$s " + name);
            add(spirit.getLangKey(), name);
        });

        addSpiritFlavour(MeldSpiritTypes.BOREAL_SPIRIT, "Frozen");

        add("itemGroup.meld_fusion_of_souls", "Meld: Fusion of Souls");
        add("itemGroup.meld_imbued_artifice", "Meld: Imbued Artifice");
    }

    @Override
    public String getName() {
        return "Meld Lang Entries";
    }

    public String makeProper(String s) {
        s = s
                .replaceAll("Of", "of")
                .replaceAll("The", "the")
                .replaceAll("Soul Stained", "Soulstained")
                .replaceAll("Soul Hunter", "Soulhunter");
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public void addSpiritFlavour(SpiritHolder<SpiritArcanaType> spiritType, String flavour) {
        add(spiritType.value().getFlavourKey(), flavour);
    }

    public String correctItemName(String name) {
        if (name.contains("music_disc")) {
            return "music_disc";
        }
        if ((!name.endsWith("_bricks"))) {
            if (name.contains("bricks")) {
                name = name.replaceFirst("bricks", "brick");
            }
        }
        if ((!name.endsWith("_boards"))) {
            if (name.contains("boards")) {
                name = name.replaceFirst("boards", "board");
            }
        }
        if (name.contains("_fence") || name.contains("_button")) {
            if (name.contains("planks")) {
                name = name.replaceFirst("_planks", "");
            }
        }
        if (name.startsWith("trans_")) {
            //TODO: replace this with just...
            // replace(ItemRegistry.WEAVERS_WORKBENCH.get(), this::makeProperEnglish);
            // no need to run the damn code on every single item, while filtering prideweaves
            return name;
        }
        return makeProperEnglish(name);
    }

    public String makeProperEnglish(String name) {
        String[] replacements = new String[]{"ns_", "rs_", "ts_"};
        String properName = name;
        for (String replacement : replacements) {
            int index = properName.indexOf(replacement);
            if (index != -1) {
                properName = properName.replaceFirst("s_", "'s_");
                break;
            }
        }
        return properName;
    }
}
