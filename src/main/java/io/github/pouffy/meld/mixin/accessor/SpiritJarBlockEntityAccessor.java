package io.github.pouffy.meld.mixin.accessor;

import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.data.component.SpiritJarContentsComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpiritJarBlockEntity.class)
public interface SpiritJarBlockEntityAccessor {

    @Accessor
    void setContents(SpiritJarContentsComponent contents);
}
