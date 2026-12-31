package chylex.hee.render.model;

import net.minecraft.client.model.ModelRenderer;

final class ModelUtil {

    private ModelUtil() {}

    static void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}
