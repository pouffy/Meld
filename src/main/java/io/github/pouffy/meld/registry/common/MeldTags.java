package io.github.pouffy.meld.registry.common;

import com.sammy.malum.MalumMod;
import io.github.pouffy.meld.Meld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class MeldTags {

    public static class ItemTags {
        public static final TagKey<Item> FUSED_SPIRITS = tag("fused_spirits");

        private static TagKey<Item> modTag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.parse(path));
        }

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, Meld.meldPath(path));
        }

        private static TagKey<Item> commonTag(String name) {
            return net.minecraft.tags.ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }
}
