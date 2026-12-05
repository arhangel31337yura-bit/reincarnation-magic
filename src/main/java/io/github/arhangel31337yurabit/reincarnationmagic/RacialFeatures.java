package io.github.arhangel31337yurabit.reincarnationmagic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class RacialFeatures extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, "racial_features"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ReincarnationMagic.ID, "textures/entity/racial_features.png");

    private final ModelPart elf;
    private final ModelPart beast;
    private final ModelPart migurd;
    private final ModelPart superd;

    RacialFeatures(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer, ModelPart root) {
        super(renderer);
        elf = root.getChild("elf");
        beast = root.getChild("beast");
        migurd = root.getChild("migurd");
        superd = root.getChild("superd");
    }

    static LayerDefinition model() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("elf", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-5.8F, -5.7F, -0.5F, 2, 1, 1)
                .addBox(3.8F, -5.7F, -0.5F, 2, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("beast", CubeListBuilder.create().texOffs(8, 0)
                .addBox(-4, -10, -1.5F, 2, 2, 2)
                .addBox(2, -10, -1.5F, 2, 2, 2), PartPose.ZERO);
        root.addOrReplaceChild("migurd", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-4.4F, -4.5F, 2.0F, 1, 6, 1)
                .addBox(3.4F, -4.5F, 2.0F, 1, 6, 1), PartPose.ZERO);
        root.addOrReplaceChild("superd", CubeListBuilder.create().texOffs(24, 0)
                .addBox(-1, -6.4F, -4.45F, 2, 1, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
        CharacterProfile profile = ClientProfiles.get(player.getUUID());
        if (profile == null || player.isInvisible() || player.isSpectator()) {
            return;
        }
        ModelPart feature = switch (profile.race()) {
            case ELF -> elf;
            case BEAST -> beast;
            case MIGURD -> migurd;
            case SUPERD -> superd;
            default -> null;
        };
        if (feature != null) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            feature.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                    OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
}
