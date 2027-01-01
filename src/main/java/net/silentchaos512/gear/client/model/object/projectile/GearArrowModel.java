package net.silentchaos512.gear.client.model.object.projectile;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.Set;

/**
 * Arrows and darts, with a separate model part for each gear part so they can have different colors. Unlike vanilla's
 * arrow texture, the fletching has its own area, to the right of the rod and tip.
 */
public final class GearArrowModel {
    public static final String ROD = "rod";
    public static final String TIP = "tip";
    public static final String FLETCHING = "fletching";

    // The front end of the model, same as vanilla's arrow
    private static final float FRONT = 4f;
    private static final int TIP_LENGTH = 3;
    private static final int FLETCHING_LENGTH = 4;
    private static final int TIP_U = 13;
    private static final int FLETCHING_U = 16;

    private GearArrowModel() {
    }

    public static ModelPart arrow() {
        return createBodyLayer(13).bakeRoot();
    }

    public static ModelPart dart() {
        return createBodyLayer(8).bakeRoot();
    }

    /**
     * @param rodLength Length in pixels, not including the tip. Shorter rods use the right end of the texture's rod.
     */
    private static LayerDefinition createBodyLayer(int rodLength) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float back = FRONT - TIP_LENGTH - rodLength;

        PartDefinition rod = root.addOrReplaceChild(ROD, CubeListBuilder.create(), PartPose.ZERO);
        addCross(rod, back, rodLength, TIP_U - rodLength);
        rod.addOrReplaceChild("back", backFace(5, 4, 1), backPose(back + 1));

        PartDefinition tip = root.addOrReplaceChild(TIP, CubeListBuilder.create(), PartPose.ZERO);
        addCross(tip, FRONT - TIP_LENGTH, TIP_LENGTH, TIP_U);

        PartDefinition fletching = root.addOrReplaceChild(FLETCHING, CubeListBuilder.create(), PartPose.ZERO);
        addCross(fletching, back, FLETCHING_LENGTH, FLETCHING_U);
        fletching.addOrReplaceChild("back", backFace(0, 0, 5), backPose(back + 1));

        return LayerDefinition.create(mesh.transformed(pose -> pose.scaled(0.9F)), 32, 32);
    }

    private static void addCross(PartDefinition part, float x, int length, int u) {
        // Only one side, because the render type draws both sides of it
        CubeListBuilder plane = CubeListBuilder.create().texOffs(u, 0).addBox(x, -2.5F, 0.0F, length, 5.0F, 0.0F, Set.of(Direction.NORTH));
        part.addOrReplaceChild("cross_1", plane, new PartPose(0, 0, 0, Mth.PI / 4, 0, 0, 1, 0.8F, 1));
        part.addOrReplaceChild("cross_2", plane, new PartPose(0, 0, 0, Mth.PI * 3 / 4, 0, 0, 1, 0.8F, 1));
    }

    private static CubeListBuilder backFace(int u, int v, int size) {
        return CubeListBuilder.create().texOffs(u, v).addBox(0.0F, -size / 2f, -size / 2f, 0.0F, size, size, Set.of(Direction.WEST));
    }

    private static PartPose backPose(float x) {
        return PartPose.offsetAndRotation(x, 0.0F, 0.0F, Mth.PI / 4, 0.0F, 0.0F).withScale(0.8F);
    }
}
