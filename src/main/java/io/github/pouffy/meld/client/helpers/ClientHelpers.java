package io.github.pouffy.meld.client.helpers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

import static io.github.pouffy.meld.common.helpers.PositionHelpers.toRadians;

public class ClientHelpers {

    public static BakedModel getResourceModel(ResourceLocation id) {
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(id));
        return model != Minecraft.getInstance().getModelManager().getMissingModel() ? model : null;
    }



    public static Quaternionf rotateX(float degrees) {
        return new Quaternionf().rotateX(toRadians(degrees));
    }

    public static Quaternionf rotateY(float degrees) {
        return new Quaternionf().rotateY(toRadians(degrees));
    }

    public static Quaternionf rotateZ(float degrees) {
        return new Quaternionf().rotateZ(toRadians(degrees));
    }
}
