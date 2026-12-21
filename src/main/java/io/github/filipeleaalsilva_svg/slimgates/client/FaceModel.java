package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.Java8;
import io.github.filipeleaalsilva_svg.slimgates.Connections;
import io.github.filipeleaalsilva_svg.slimgates.FacePart;
import io.github.filipeleaalsilva_svg.slimgates.FaceRules;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot;
import io.github.filipeleaalsilva_svg.slimgates.WireAppearance;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.BlockRenderLayer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.util.vector.Vector3f;
import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumMap;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import java.util.concurrent.ConcurrentHashMap;
@SideOnly(Side.CLIENT)
final class FaceModel implements IBakedModel {
    private final TextureAtlasSprite wire;
    private final TextureAtlasSprite plate;
    private final GateModel gates;
    private final TextureAtlasSprite[] insulated;
    private final ConcurrentHashMap<Integer, List<BakedQuad>> variants = new ConcurrentHashMap<>();
    private final IBakedModel inventoryParent;
    private final EnumMap<TransformType, Pair<IBakedModel, Matrix4f>> gateViews;
    private final List<BakedQuad> inventory;
    private final ConcurrentHashMap<Integer, List<BakedQuad>> meshes = new ConcurrentHashMap<>();

    FaceModel(TextureAtlasSprite wire, TextureAtlasSprite plate, TextureAtlasSprite[] insulated,
              IBakedModel inventoryParent, boolean thick, GateModel gates) {
        this.insulated = insulated;
        this.wire = wire;
        this.plate = plate;
        this.gates = gates;
        gateViews = null;
        this.inventoryParent = inventoryParent;
        inventory = inventoryParent == null ? null : bakeWire(EnumFacing.DOWN, 0xAA, true, thick);
    }

    FaceModel(TextureAtlasSprite base, IBakedModel parent, List<BakedQuad> icon) {
        wire = base;
        inventoryParent = parent;
        inventory = icon;
        gateViews = new EnumMap<>(TransformType.class);
        // The plate sits near the bottom of the block. Reframe the item once at bake time.
        for (TransformType type : TransformType.values()) {
            Matrix4f original = parent.handlePerspective(type).getRight();
            if (original == null) continue;
            Matrix4f view = new Matrix4f(original);
            switch (type) {
            case FIRST_PERSON_LEFT_HAND: case FIRST_PERSON_RIGHT_HAND: {
                    Matrix4f tilt = new Matrix4f();
                    tilt.rotX(.35f);
                    view.mul(tilt, original);
                    view.m13 += .24f;
                } break;
            case THIRD_PERSON_LEFT_HAND: case THIRD_PERSON_RIGHT_HAND: view.m13 += .1f;; break;
            case GUI: view.m13 += .15f;; break;
            default: { } break;
        }
            gateViews.put(type, Pair.of(this, view));
        }
        gates = null;
        plate = null;
        insulated = null;
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long seed) {
        if (side != null) return java.util.Collections.emptyList();
        if (inventory != null) return inventory;
        if (!(state instanceof IExtendedBlockState)) return java.util.Collections.emptyList();
        IExtendedBlockState extended = (IExtendedBlockState) state;
        FaceSnapshot snapshot = extended.getValue(FaceSnapshot.PROPERTY);
        if (snapshot == null || snapshot.slots().isEmpty()) return java.util.Collections.emptyList();
        if (snapshot.slots().size() == 1) return mesh(snapshot, snapshot.slots().get(0));
        List<BakedQuad> result = new ArrayList<>();
        for (FaceSnapshot.Slot slot : snapshot.slots()) result.addAll(mesh(snapshot, slot));
        return result;
    }

    private List<BakedQuad> mesh(FaceSnapshot snapshot, FaceSnapshot.Slot slot) {
        EnumFacing face = slot.face();
        net.minecraft.util.BlockRenderLayer layer = MinecraftForgeClient.getRenderLayer();
        io.github.filipeleaalsilva_svg.slimgates.FacePart part = slot.part();
        if (part.gate() != null) {
            if (layer != null && layer != BlockRenderLayer.CUTOUT) return java.util.Collections.emptyList();
            List<net.minecraft.client.renderer.block.model.BakedQuad> body = gates.mesh(part.gate(), face, part.rotation(), part.shape(), part.state());
            if (part.gate() != GateLogic.COUNTER) return body;
            return gates.withPointer(body,face,part.rotation(),part.shape(),
                    GateGeometry.counterDegrees(part.settings().value(),part.settings().max()));
        }
        if (layer != null && layer != BlockRenderLayer.SOLID) return java.util.Collections.emptyList();
        if (!slot.part().wire()) {
            return meshes.computeIfAbsent(-1 - face.getIndex(), key -> bakePlate(face));
        }
        int shape = WireAppearance.shape(slot.connections());
        boolean thick = slot.part().type() == FacePart.INSULATED;
        // At a mixed internal bend the narrower wire cannot fill the last 3/16.
        // Extend the insulated arm to the edge using the existing straight geometry.
        if (thick && snapshot.slots().size() > 1) {
            for (io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot.Slot other : snapshot.slots()) {
                if (other.part().type() != FacePart.RED_ALLOY) continue;
                for (int r = 0; r < 4; r++) {
                    if ((slot.connections() & Connections.INTERNAL << r) != 0
                            && FaceRules.tangent(face.getIndex(), r) == other.face().getIndex()) {
                        shape &= ~(1 << (2 * r));
                    }
                }
            }
        }
        int shapeKey = shape;
        int geometry = ((face.getIndex() + (thick ? 6 : 0)) << 8) | shape;
        List<BakedQuad> base = meshes.computeIfAbsent(geometry, key -> bakeWire(face, shapeKey, false, thick));
        if (!thick) return base;
        int index = 2 * slot.part().color() + (slot.signal() > 0 ? 1 : 0);
        return variants.computeIfAbsent(geometry | index << 12, key -> {
            List<BakedQuad> result = new ArrayList<>(base.size());
            for (net.minecraft.client.renderer.block.model.BakedQuad quad : base) result.add(new BakedQuadRetextured(quad, insulated[index]));
            return Java8.copyOf(result);
        });
    }

    private List<BakedQuad> bakePlate(EnumFacing face) {
        List<BakedQuad> quads = new ArrayList<>(6);
        Box box = new Box(1, 15);
        box.range(face, 6, 8);
        for (EnumFacing normal : EnumFacing.values()) {
            box.add(quads, normal, plate, -1, 0, 0, 16, 16, 0);
        }
        return Java8.copyOf(quads);
    }

    private List<BakedQuad> bakeWire(EnumFacing face, int shape, boolean item, boolean thick) {
        List<BakedQuad> quads = new ArrayList<>(24);
        int tint = thick ? -1 : face.getIndex();
        int radius = thick ? 2 : 1;
        int height = radius + 1;
        float halfUV = radius / 2F;
        Box center = new Box(8 - radius, 8 + radius);
        if (!item) center.range(face, 8 - height, 8);
        int mask = 0;
        for (int r = 0; r < 4; r++) {
            if ((shape >> (2 * r) & 3) != 0) mask |= 1 << r;
        }
        boolean junction = (mask & 5) != 0 && (mask & 10) != 0;
        float u = junction ? 12 : 4;
        center.add(quads, face.getOpposite(), wire, tint, u - halfUV, 8 - halfUV, u + halfUV, 8 + halfUV, 0);
        center.add(quads, face, wire, tint, u - halfUV, 8 - halfUV, u + halfUV, 8 + halfUV, 0);

        for (int r = 0; r < 4; r++) {
            EnumFacing dir = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
            int kind = shape >> (2 * r) & 3;
            boolean stub = mask == 0 ? r % 2 == 1 : mask == (1 << ((r + 2) & 3));
            if (kind == WireAppearance.NONE && !stub) {
                center.add(quads, dir, wire, tint, 7, 7.5F, 8, 8.5F, 0);
                continue;
            }

            // A single arm fills the shared 2x2 corner, avoiding coincident faces.
            int length;
            switch (kind) {
            case WireAppearance.NONE: length = 4; break;
            case WireAppearance.CORNER: length = 8 + height; break;
            case WireAppearance.INTERNAL: length = face.getIndex() < dir.getIndex() ? 8 : 8 - height; break;
            default: length = 8; break;
        }
            Box arm = new Box(8 - radius, 8 + radius);
            if (!item) arm.range(face, 8 - height, 8);
            arm.range(dir, radius, length);
            for (EnumFacing normal : EnumFacing.values()) {
                if (normal == dir.getOpposite()) continue;
                // The shorter arm meets the inside of the perpendicular arm.
                // Omit its end cap and trim the covered face of the longer arm.
                if (kind == WireAppearance.INTERNAL && face.getIndex() > dir.getIndex() && normal == dir) continue;
                Box surface = arm;
                int surfaceLength = length;
                if (kind == WireAppearance.INTERNAL && face.getIndex() < dir.getIndex()
                        && normal == face.getOpposite()) {
                    surface = new Box(8 - radius, 8 + radius);
                    if (!item) surface.range(face, 8 - height, 8);
                    surfaceLength = 8 - height;
                    surface.range(dir, radius, surfaceLength);
                }
                if (normal == dir) {
                    surface.add(quads, normal, wire, tint, 4 - halfUV, 12 + height / 2F, 4 + halfUV, 12 + height, 0);
                } else {
                    boolean top = normal.getAxis() == face.getAxis();
                    float left = top ? 4 - halfUV : 0;
                    if (kind == WireAppearance.INTERNAL) left += 8;
                    boolean horizontalUV = dir.getAxis() == (normal.getAxis() == EnumFacing.Axis.X
                            ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
                    surface.add(quads, normal, wire, tint, left, 8 + halfUV, left + (top ? radius : height / 2F),
                            8 + surfaceLength / 2F, horizontalUV ? 90 : 0);
                }
            }
        }
        return Java8.copyOf(quads);
    }

    /** Bounds in sixteenths. Distances are measured from the center along a signed axis. */
    private static final class Box {
        private final Vector3f from, to;
        private final FaceBakery bakery = new FaceBakery();

        Box(float min, float max) {
            from = new Vector3f(min, min, min);
            to = new Vector3f(max, max, max);
        }

        void range(EnumFacing direction, float near, float far) {
            boolean positive = direction.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE;
            float min = positive ? 8 + near : 8 - far;
            float max = positive ? 8 + far : 8 - near;
            switch (direction.getAxis()) {
            case X: { from.x = min; to.x = max; } break;
            case Y: { from.y = min; to.y = max; } break;
            case Z: { from.z = min; to.z = max; } break;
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
        if (gateViews != null && gateViews.containsKey(type)) return gateViews.get(type);
        if (inventoryParent == null) return IBakedModel.super.handlePerspective(type);
        return Pair.of(this, inventoryParent.handlePerspective(type).getRight());
    }

    @Override public boolean isAmbientOcclusion() { return false; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean isBuiltInRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleTexture() { return wire; }
    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
}
