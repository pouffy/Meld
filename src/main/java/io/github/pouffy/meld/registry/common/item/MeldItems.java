package io.github.pouffy.meld.registry.common.item;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.registry.common.MalumCreativeTabs;
import com.sammy.malum.registry.common.block.MalumBlocks;
import com.sammy.malum.registry.common.item.MalumItems;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.registry.common.MeldCreativeTabs;
import io.github.pouffy.meld.registry.common.block.MeldBlocks;
import io.github.pouffy.meld.registry.common.magic.MeldSpiritTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.systems.item.LodestoneItemProperties;

import java.util.function.Function;
import java.util.function.Supplier;

import static io.github.pouffy.meld.Meld.MELD;

public class MeldItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MELD);

    public static LodestoneItemProperties DEFAULT_PROPERTIES() {
        return new LodestoneItemProperties(MeldCreativeTabs.CONTENT);
    }

    public static <T extends Item> DeferredHolder<Item, T> register(String name, Supplier<LodestoneItemProperties> propertySupplier, Function<LodestoneItemProperties, T> function) {
        return ITEMS.register(name, () -> {
            var properties = propertySupplier.get();
            LodestoneItemProperties.addToTabSorting(Meld.meldPath(name), properties);
            return function.apply(properties);
        });
    }

    //region spirits
    public static final DeferredHolder<Item, SpiritShardItem> BOREAL_SPIRIT = register("boreal_spirit", MeldItems::DEFAULT_PROPERTIES, (p) -> new SpiritShardItem(p, MeldSpiritTypes.BOREAL_SPIRIT));
    //endregion

    public static final DeferredHolder<Item, Item> SPIRIT_FOCUS = register("spirit_focus", MeldItems::DEFAULT_PROPERTIES, (p) -> new BlockItem(MeldBlocks.SPIRIT_FOCUS.get(), p));


    @EventBusSubscriber(modid = MELD, value = Dist.CLIENT)
    public static class ClientOnly {

        @SubscribeEvent
        public static void registerExtras(FMLClientSetupEvent event) {

        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void addItemProperties(FMLClientSetupEvent event) {

        }

        @SubscribeEvent
        public static void setItemColors(RegisterColorHandlersEvent.Item event) {
            event.register((stack, tintIndex) -> ColorHelper.getColor(((SpiritShardItem) stack.getItem()).getSpiritHolder().getItemColor()),
                    BOREAL_SPIRIT.get());
        }
    }
}
