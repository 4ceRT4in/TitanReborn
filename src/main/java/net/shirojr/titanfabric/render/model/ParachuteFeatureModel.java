package net.shirojr.titanfabric.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

@SuppressWarnings("rawtypes")
@Environment(EnvType.CLIENT)
public class ParachuteFeatureModel extends HierarchicalModel {
    private final ModelPart root;
    private final ModelPart glider;
    private final ModelPart strings;

    public ParachuteFeatureModel(ModelPart root) {
        this.root = root;
        this.glider = root.getChild("glider");
        this.strings = root.getChild("strings");
        getModelData();
    }

    @Override
    public ModelPart root() {
        return root;
    }

    public static LayerDefinition getModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();

        PartDefinition glider = modelPartData.addOrReplaceChild("glider", CubeListBuilder.create().texOffs(0, 9).addBox(-0.3523F, 0.2288F, -2.0F, 4.7046F, 0.05F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 10.0F, -2.0F));

        glider.addOrReplaceChild("glider_top_right_r1", CubeListBuilder.create().texOffs(2, 9).mirror().addBox(0.0F, -0.125F, -4.0F, 4.0F, 0.05F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-4.0F, 1.875F, 2.0F, 0.0F, 0.0F, -0.3927F));

        glider.addOrReplaceChild("glider_top_left_r1", CubeListBuilder.create().texOffs(3, 9).addBox(-4.0F, -0.125F, -4.0F, 4.0F, 0.05F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8.0F, 1.875F, 2.0F, 0.0F, 0.0F, 0.3927F));

        PartDefinition strings = modelPartData.addOrReplaceChild("strings", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        strings.addOrReplaceChild("strings_back_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -9.0F, 0.0F, 12.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.5F, -0.3927F, 0.0F, 0.0F));

        strings.addOrReplaceChild("strings_front_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -9.0F, 0.0F, 12.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 4.0F, -0.5F, 0.3927F, 0.0F, 0.0F));

        return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(Entity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

    }
}
