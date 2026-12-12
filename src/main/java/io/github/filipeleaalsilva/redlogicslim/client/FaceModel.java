package io.github.filipeleaalsilva.redlogicslim.client;

import io.github.filipeleaalsilva.redlogicslim.FacePart;
import io.github.filipeleaalsilva.redlogicslim.FaceRules;
import io.github.filipeleaalsilva.redlogicslim.FaceSnapshot;
import io.github.filipeleaalsilva.redlogicslim.WireAppearance;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.util.vector.Vector3f;

import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@SideOnly(Side.CLIENT)
final class FaceModel implements IBakedModel {
    private final TextureAtlasSprite wire;
    private final TextureAtlasSprite plate;
    private final IBakedModel inventoryParent;
    private final List<BakedQuad> inventory;
    private final ConcurrentHashMap<Integer, List<BakedQuad>> meshes = new ConcurrentHashMap<>();

    FaceModel(TextureAtlasSprite wire, TextureAtlasSprite plate, IBakedModel inventoryParent) {
        this.wire = wire;
        this.plate = plate;
        this.inventoryParent = inventoryParent;
        inventory = inventoryParent == null ? null : bakeWire(EnumFacing.DOWN, 0xAA, true);
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long seed) {
        if (side != null) return List.of();
        if (inventory != null) return inventory;
        if (!(state instanceof IExtendedBlockState extended)) return List.of();
        FaceSnapshot snapshot = extended.getValue(FaceSnapshot.PROPERTY);
        if (snapshot == null || snapshot.slots().isEmpty()) return List.of();
        if (snapshot.slots().size() == 1) return mesh(snapshot.slots().getFirst());
        List<BakedQuad> result = new ArrayList<>();
        for (FaceSnapshot.Slot slot : snapshot.slots()) result.addAll(mesh(slot));
        return result;
    }

    private List<BakedQuad> mesh(FaceSnapshot.Slot slot) {
        EnumFacing face = slot.face();
        if (slot.part().type() == FacePart.PLACEHOLDER) {
            return meshes.computeIfAbsent(-1 - face.getIndex(), key -> bakePlate(face));
        }
        int shape = WireAppearance.shape(slot.connections());
        return meshes.computeIfAbsent((face.getIndex() << 8) | shape, key -> bakeWire(face, shape, false));
    }

    private List<BakedQuad> bakePlate(EnumFacing face) {
        List<BakedQuad> quads = new ArrayList<>(6);
        Box box = new Box(1, 15);
        box.range(face, 6, 8);
        for (EnumFacing normal : EnumFacing.values()) {
            box.add(quads, normal, plate, -1, 0, 0, 16, 16, 0);
        }
        return List.copyOf(quads);
    }

    private List<BakedQuad> bakeWire(EnumFacing face, int shape, boolean item) {
        List<BakedQuad> quads = new ArrayList<>(24);
        int tint = face.getIndex();
        Box center = new Box(7, 9);
        if (!item) center.range(face, 6, 8);
        int mask = 0;
        for (int r = 0; r < 4; r++) {
            if ((shape >> (2 * r) & 3) != 0) mask |= 1 << r;
        }
        boolean junction = (mask & 5) != 0 && (mask & 10) != 0;
        float u = junction ? 12 : 4;
        center.add(quads, face.getOpposite(), wire, tint, u - .5F, 7.5F, u + .5F, 8.5F, 0);
        center.add(quads, face, wire, tint, u - .5F, 7.5F, u + .5F, 8.5F, 0);

        for (int r = 0; r < 4; r++) {
            EnumFacing dir = EnumFacing.byIndex(FaceRules.tangent(tint, r));
            int kind = shape >> (2 * r) & 3;
            boolean stub = mask == 0 ? r % 2 == 1 : mask == (1 << ((r + 2) & 3));
            if (kind == WireAppearance.NONE && !stub) {
                center.add(quads, dir, wire, tint, 7, 7.5F, 8, 8.5F, 0);
                continue;
            }

            // A single arm fills the shared 2x2 corner, avoiding coincident faces.
            int length = switch (kind) {
                case WireAppearance.NONE -> 4;
                case WireAppearance.CORNER -> 10;
                case WireAppearance.INTERNAL -> tint < dir.getIndex() ? 8 : 6;
                default -> 8;
            };
            Box arm = new Box(7, 9);
            if (!item) arm.range(face, 6, 8);
            arm.range(dir, 1, length);
            for (EnumFacing normal : EnumFacing.values()) {
                if (normal == dir.getOpposite()) continue;
                if (normal == dir) {
                    arm.add(quads, normal, wire, tint, 3.5F, 13, 4.5F, 14, 0);
                } else {
                    boolean top = normal.getAxis() == face.getAxis();
                    float left = top ? 3.5F : 0;
                    if (kind == WireAppearance.INTERNAL) left += 8;
                    boolean horizontalUV = dir.getAxis() == (normal.getAxis() == EnumFacing.Axis.X
                            ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
                    arm.add(quads, normal, wire, tint, left, 8.5F, left + 1,
                            8 + length / 2F, horizontalUV ? 90 : 0);
                }
            }
        }
        return List.copyOf(quads);
    }

    /** Bounds in sixteenths. Distances are measured from the center along a signed axis. */
    private static final class Box {
        private final Vector3f from, to;
        private final FaceBakery bakery = new FaceBakery();

        Box(float min, float max) {
            from = new Vector3f(min, min, min);
            to = new Vector3f(max, max, max);
        }

        void range(EnumFacing direction, int near, int far) {
            boolean positive = direction.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE;
            float min = positive ? 8 + near : 8 - far;
            float max = positive ? 8 + far : 8 - near;
            switch (direction.getAxis()) {
                case X -> { from.x = min; to.x = max; }
                case Y -> { from.y = min; to.y = max; }
                case Z -> { from.z = min; to.z = max; }
            }
        }

        void add(List<BakedQuad> quads, EnumFacing normal, TextureAtlasSprite sprite, int tint,
                 float u1, float v1, float u2, float v2, int rotation) {
            BlockFaceUV uv = new BlockFaceUV(new float[]{u1, v1, u2, v2}, rotation);
            BlockPartFace face = new BlockPartFace(null, tint, "", uv);
            quads.add(bakery.makeBakedQuad(from, to, face, sprite, normal, ModelRotation.X0_Y0, null, false, true));
        }
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
        if (inventoryParent == null) return IBakedModel.super.handlePerspective(type);
        return Pair.of(this, inventoryParent.handlePerspective(type).getRight());
    }

    @Override public boolean isAmbientOcclusion() { return false; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean isBuiltInRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleTexture() { return wire; }
    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
}
