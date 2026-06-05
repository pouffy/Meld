package io.github.pouffy.meld.common.block;

import io.github.pouffy.meld.core.systems.shapes.ShapeBuilder;
import io.github.pouffy.meld.core.systems.shapes.ShapeSource;
import io.github.pouffy.meld.core.systems.shapes.VoxelShaper;

public class MeldShapes {

    private static final VoxelShaper spiritFocusCore = ShapeBuilder.shape(4, 0, 4, 12, 2, 12).forDirectional();
    private static final VoxelShaper visualSpiritFocus = ShapeBuilder.shape(4, 0, 4, 12, 2, 12).add(3,3,3,13,13,13).forDirectional();

    public static final ShapeSource spiritFocus = ShapeSource.of(spiritFocusCore).with(visualSpiritFocus, ShapeSource.Type.VISUAL);
}
