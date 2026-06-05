package io.github.pouffy.meld.events;

import io.github.pouffy.meld.registry.common.MeldDataMaps;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber()
public class SetupEvents {

    @SubscribeEvent
    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        MeldDataMaps.registerDataMapTypes(event);
    }
}
