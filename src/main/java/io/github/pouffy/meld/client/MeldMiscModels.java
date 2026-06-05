package io.github.pouffy.meld.client;

import io.github.pouffy.meld.Meld;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.UnknownNullability;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import static io.github.pouffy.meld.Meld.meldPath;

public class MeldMiscModels {
    private static final ResourceLocation spiritFocusLensId = meldPath("block/spirit_focus/lens");
    private static final ResourceLocation spiritFocusLensOpenId = spiritFocusLensId.withSuffix("_open");

    public static final MeldMiscModels INSTANCE = new MeldMiscModels();

    private final Map<ResourceLocation, Function<BakedModel, BakedModel>> afterBakeModifiers;
    private final Map<ResourceLocation, Consumer<BakedModel>> modelConsumers;

    public boolean registeredModels = false;

    @UnknownNullability
    public BakedModel spiritFocusLensModel,
            spiritFocusLensOpenModel
            ;

    public void onModelRegister(ResourceManager rm, Consumer<ResourceLocation> consumer) {
        modelConsumers.keySet().forEach(consumer);

        if (!registeredModels) {
            registeredModels = true;
        }
    }

    public void onModelBake(ModelBakery loader, Map<ModelResourceLocation, BakedModel> map) {
        if (!registeredModels) {
            Meld.LOGGER.error("Additional models failed to register! Aborting baking models to avoid early crashing.");
            return;
        }
        afterBakeModifiers.forEach((resourceLocation, afterBakeModifier) -> map
                .computeIfPresent(new ModelResourceLocation(resourceLocation, ""),
                        (resourceLoc, bakedModel) -> afterBakeModifier.apply(bakedModel)));
        modelConsumers.forEach((resourceLocation, bakedModelConsumer) -> bakedModelConsumer
                .accept(map.get(new ModelResourceLocation(resourceLocation, "standalone"))));
    }

    private ResourceLocation stripBlockPrefix(ResourceLocation id) {
        String path = id.getPath();
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path.startsWith("block/") ? path.substring(6) : path);
    }

    private MeldMiscModels() {
        afterBakeModifiers = new HashMap<>();

        modelConsumers = new HashMap<>();

        modelConsumers.put(spiritFocusLensId, bakedModel -> this.spiritFocusLensModel = bakedModel);
        modelConsumers.put(spiritFocusLensOpenId, bakedModel -> this.spiritFocusLensOpenModel = bakedModel);
    }

    private static BakedModel[] getBakedModels(Map<ResourceLocation, Consumer<BakedModel>> consumers, ResourceLocation[] ids) {
        final BakedModel[] bakedModels = new BakedModel[ids.length];
        for (int i = 0; i < ids.length; i++) {
            int index = i;
            consumers.put(ids[index], bakedModel -> bakedModels[index] = bakedModel);
        }
        return bakedModels;
    }
}
