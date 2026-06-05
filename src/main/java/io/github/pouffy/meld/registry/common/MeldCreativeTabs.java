package io.github.pouffy.meld.registry.common;

import com.sammy.malum.MalumMod;
import com.sammy.malum.registry.common.item.MalumItems;
import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.registry.common.item.MeldItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MeldCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Meld.MELD);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CONTENT = CREATIVE_MODE_TABS.register("meld_content",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Meld.MELD + "_fusion_of_souls"))
                    .withTabsAfter(MalumMod.malumPath("meld_artifice"))
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                    .icon(() -> MeldItems.BOREAL_SPIRIT.get().getDefaultInstance()).build()
    );

    //public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CONSTRUCTS = CREATIVE_MODE_TABS.register("meld_artifice",
    //        () -> CreativeModeTab.builder()
    //                .title(Component.translatable("itemGroup." + Meld.MELD + "_imbued_artifice"))
    //                .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
    //                .icon(() -> MeldItems.BOREAL_SPIRIT.get().getDefaultInstance()).build()
    //);
}
