package io.github.pouffy.meld.registry.common.magic;

import com.sammy.malum.core.systems.registry.DeferredSpiritTypes;
import com.sammy.malum.core.systems.registry.SpiritHolder;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import com.sammy.malum.core.systems.spirit.type.SpiritColorProperties;
import io.github.pouffy.meld.Meld;
import io.github.pouffy.meld.registry.common.item.MeldItems;
import team.lodestar.lodestone.systems.easing.Easing;

import java.awt.*;

public class MeldSpiritTypes {

    public static final DeferredSpiritTypes SPIRIT_TYPES = DeferredSpiritTypes.create(Meld.MELD);

    public static SpiritColorProperties BOREAL_COLORS() {
        return SpiritColorProperties.create(new Color(122, 185, 243), new Color(198, 236, 233))
                .setColorCoefficient(1.1f).setColorEasing(Easing.SINE_IN).build();
    }

    public static final SpiritHolder<SpiritArcanaType> BOREAL_SPIRIT = SPIRIT_TYPES.register("boreal", () -> new SpiritArcanaType(BOREAL_COLORS(), MeldItems.BOREAL_SPIRIT));
}
