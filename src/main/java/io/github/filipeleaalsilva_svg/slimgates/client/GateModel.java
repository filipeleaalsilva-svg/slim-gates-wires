package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.Java8;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import io.github.filipeleaalsilva_svg.slimgates.SlimGates;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static io.github.filipeleaalsilva_svg.slimgates.client.GateGeometry.*;
@SideOnly(Side.CLIENT)
final class GateModel {
    static final String ROOT = "blocks/integration/";
    private final TextureAtlasSprite base, border, off, on, unlit, lit;
    private final Map<Layout, List<List<Rect>>> masks = new HashMap<>();
    private final TextureAtlasSprite lever, chipOff, chipOn;
    final TextureAtlasSprite pointerSprite;
    final List<Vertex[]> pointer;
    private final List<List<Vertex[]>> chips, comparatorChips;
    private final TextureAtlasSprite[] minus, plus;
    private final List<Vertex[]> leverOn, leverOff;
    private final List<Vertex[]> plate;

    private static final class Key {
        private final GateLogic gate;
        private final EnumFacing face;
        private final int rotation;
        private final int variant;
        private final Lights lights;

        private Key(GateLogic gate, EnumFacing face, int rotation, int variant, Lights lights) {
            this.gate = gate;
            this.face = face;
            this.rotation = rotation;
            this.variant = variant;
            this.lights = lights;
        }

        public GateLogic gate() { return gate; }

        public EnumFacing face() { return face; }

        public int rotation() { return rotation; }

        public int variant() { return variant; }

        public Lights lights() { return lights; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Key)) return false;
            Key that = (Key) other;
            return java.util.Objects.equals(gate, that.gate) && java.util.Objects.equals(face, that.face) && rotation == that.rotation && variant == that.variant && java.util.Objects.equals(lights, that.lights);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(gate);
            result = 31 * result + java.util.Objects.hashCode(face);
            result = 31 * result + rotation;
            result = 31 * result + variant;
            result = 31 * result + java.util.Objects.hashCode(lights);
            return result;
        }

        @Override public String toString() {
            return "Key[gate=" + gate + ", " + "face=" + face + ", " + "rotation=" + rotation + ", " + "variant=" + variant + ", " + "lights=" + lights + "]";
        }
}
    private final Map<Key, List<BakedQuad>> cache = new ConcurrentHashMap<>();
    // Each orientation shares the same base and the same component quads across all states.
    private static final class Component {
        private final Frame frame;
        private final Object shape;
        private final TextureAtlasSprite sprite;

        private Component(Frame frame, Object shape, TextureAtlasSprite sprite) {
            this.frame = frame;
            this.shape = shape;
            this.sprite = sprite;
        }

        public Frame frame() { return frame; }

        public Object shape() { return shape; }

        public TextureAtlasSprite sprite() { return sprite; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Component)) return false;
            Component that = (Component) other;
            return java.util.Objects.equals(frame, that.frame) && java.util.Objects.equals(shape, that.shape) && java.util.Objects.equals(sprite, that.sprite);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(frame);
            result = 31 * result + java.util.Objects.hashCode(shape);
            result = 31 * result + java.util.Objects.hashCode(sprite);
            return result;
        }

        @Override public String toString() {
            return "Component[frame=" + frame + ", " + "shape=" + shape + ", " + "sprite=" + sprite + "]";
        }
}
    private final Map<Component, List<BakedQuad>> components = new ConcurrentHashMap<>();

    private static IResource resource(String path) throws IOException {
        return Minecraft.getMinecraft().getResourceManager().getResource(
                new ResourceLocation(SlimGates.ID, "textures/" + path));
    }

    GateModel() {
        net.minecraft.client.renderer.texture.TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        String root = SlimGates.ID + ":" + ROOT;
        base = atlas.getAtlasSprite(root + "base");
        border = atlas.getAtlasSprite(root + "surface/bordermatte");
        off = atlas.getAtlasSprite(root + "surface/wirematte-off");
        on = atlas.getAtlasSprite(root + "surface/wirematte-on");
        unlit = atlas.getAtlasSprite("minecraft:blocks/redstone_torch_off");
        lit = atlas.getAtlasSprite("minecraft:blocks/redstone_torch_on");
        lever = atlas.getAtlasSprite(root + "lever");
        minus = new TextureAtlasSprite[]{atlas.getAtlasSprite(root+"minuschipoff"),atlas.getAtlasSprite(root+"minuschipon")};
        plus = new TextureAtlasSprite[]{atlas.getAtlasSprite(root+"pluschipoff"),atlas.getAtlasSprite(root+"pluschipon")};
        chipOff = atlas.getAtlasSprite(root + "yellowchipoff");
        chipOn = atlas.getAtlasSprite(root + "yellowchipon");
        pointerSprite = atlas.getAtlasSprite(root + "pointer");
        try {
            pointer = readObj("pointer",0,0,0);
            comparatorChips = Java8.list(readObj("chip",5,0,8),readObj("chip",11,0,8));
            chips = Java8.list(readObj("chip",8,0,5.5f),readObj("chip",11.5f,0,11.5f),
                    readObj("chip",4.5f,0,11.5f));
            plate = readObj("base", 8, 0, 8);
            leverOn = readObj("leveron", 11, 2, 8);
            leverOff = readObj("leveroff", 11, 2, 8);
            for (GateLogic gate : GateLogic.values()) {
                for (int h = 0; h < gate.shapes(); h++) {
                    Layout layout = layout(gate, h);
                    if (masks.containsKey(layout)) continue;
                    ArrayList<List<Rect>> tracks = new ArrayList<List<Rect>>();
                    for (int i = 0; i < layout.count(); i++) {
                        try (net.minecraft.client.resources.IResource mask = resource(ROOT + "surface/" + layout.name() + "-" + i + ".png")) {
                            tracks.add(rectangles(ImageIO.read(mask.getInputStream())));
                        }
                    }
                    masks.put(layout, tracks);
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Loading gate geometry", ex);
        }
    }

    private static List<Vertex[]> readObj(String name, float x, float y, float z) throws IOException {
        try (net.minecraft.client.resources.IResource file = resource("obj/integration/" + name + ".obj")) {
            return obj(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8), x, y, z);
        }
    }

    List<BakedQuad> mesh(GateLogic gate, EnumFacing face, int rotation, int shape, int state) {
        int variant = gate == GateLogic.REPEATER || gate == GateLogic.RS_LATCH || gate == GateLogic.COUNTER || gate == GateLogic.COMPARATOR ? shape : 0;
        return cache.computeIfAbsent(new Key(gate, face, rotation, variant, lights(gate, shape, state)), this::assemble);
    }

    // Cache the needle independently so each angle is shared across all track and torch states.
    List<BakedQuad> withPointer(List<BakedQuad> body, EnumFacing face, int rotation, int shape, int degrees) {
        Frame frame = Frame.of(face,rotation);
        boolean clock = degrees == 0;
        if (shape == 1) frame = frame.reflected();
        List<net.minecraft.client.renderer.block.model.BakedQuad> needle = components.computeIfAbsent(new Component(frame, degrees, pointerSprite),
                c -> needle(c.frame, degrees, clock));
        ArrayList<net.minecraft.client.renderer.block.model.BakedQuad> result = new ArrayList<BakedQuad>(body.size()+needle.size());
        result.addAll(body);
        result.addAll(needle);
        return result;
    }

    private List<BakedQuad> needle(Frame frame, int degrees, boolean clock) {
        double angle = Math.PI - Math.toRadians(degrees);
        double scale = clock ? 1 : 1.2;
        float cos = (float)(scale * Math.cos(angle)), sin = (float)(scale * Math.sin(angle));
        ArrayList<net.minecraft.client.renderer.block.model.BakedQuad> quads = new ArrayList<BakedQuad>();
        for (Vertex[] source : pointer) {
            Vertex[] quad = new Vertex[4];
            for (int i=0; i<4; i++) {
                Vertex v = source[i];
                quad[i] = new Vertex((clock ? 8 : 11)+cos*v.x()+sin*v.z(), 7+v.y(),
                        8+cos*v.z()-sin*v.x(),v.u(),v.v());
            }
            quads.add(bake(frame,pointerSprite,quad,0));
        }
        return Java8.copyOf(quads);
    }

    private List<BakedQuad> plateMesh(Frame frame) {
        return components.computeIfAbsent(new Component(frame, plate, base),
                c -> plate.stream().map(q -> bake(frame, base, q, .0002f)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList)));
    }

    private List<BakedQuad> assemble(Key key) {
        Frame regular = Frame.of(key.face, key.rotation);
        Frame frame = oriented(regular,key.gate,key.variant);
        Lights lights = key.lights;
        ArrayList<net.minecraft.client.renderer.block.model.BakedQuad> result = new ArrayList<BakedQuad>();
        result.addAll(plateMesh(frame));
        if (key.gate == GateLogic.TOGGLE_LATCH) {
            List<Vertex[]> handle = (lights.torches() & 1) != 0 ? leverOn : leverOff;
            result.addAll(components.computeIfAbsent(new Component(frame, handle, lever),
                    c -> handle.stream().map(q -> bake(frame, lever, q, 0)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList))));
        }
        if (key.gate == GateLogic.RANDOMIZER) {
            for (int i=0; i<chips.size(); i++) {
                List<Vertex[]> chip = chips.get(i);
                net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = (lights.torches() & 1 << i) == 0 ? chipOff : chipOn;
                result.addAll(components.computeIfAbsent(new Component(frame,chip,sprite),
                        c -> chip.stream().map(q -> bake(frame,sprite,q,0)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList))));
            }
        }
        if (key.gate == GateLogic.COMPARATOR) {
            // The signs keep their original positions even on a mirrored board.
            for (int i=0; i<2; i++) {
                List<Vertex[]> chip = comparatorChips.get(i);
                net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = (i == 0 ? minus : plus)[lights.torches() >> (i+1) & 1];
                result.addAll(components.computeIfAbsent(new Component(regular,chip,sprite),
                        c -> chip.stream().map(q -> bake(regular,sprite,q,0)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList))));
            }
        }
        List<List<Rect>> tracks = masks.get(layout(key.gate, key.variant));
        for (int i = 0; i < tracks.size(); i++) {
            int bit = 1 << i;
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = (lights.disabled() & bit) != 0 ? border : (lights.on() & bit) != 0 ? on : off;
            for (Rect rect : tracks.get(i)) {
                result.addAll(components.computeIfAbsent(new Component(frame, rect, sprite),
                        c -> track(frame, rect, sprite)));
            }
        }
        List<Torch> torches = torches(key.gate, key.variant);
        for (int i = 0; i < torches.size(); i++) {
            Torch torch = torches.get(i);
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = (lights.torches() & 1 << i) != 0 ? lit : unlit;
            result.addAll(components.computeIfAbsent(new Component(frame, torch, sprite),
                    c -> torch(frame, torch, sprite)));
        }
        return Java8.copyOf(result);
    }

    private List<BakedQuad> track(Frame frame, Rect rect, TextureAtlasSprite sprite) {
        ArrayList<net.minecraft.client.renderer.block.model.BakedQuad> quads = new ArrayList<BakedQuad>(10);
        for (int layer = 0; layer < 2; layer++) {
            Rect r = layer == 0 ? rect.border() : rect;
            net.minecraft.client.renderer.texture.TextureAtlasSprite texture = layer == 0 ? border : sprite;
            float d = layer == 0 ? .0032f : 0;
            float x = r.x()/2f + d, z = r.z()/2f + d, endX = r.endX()/2f - d, endZ = r.endZ()/2f - d;
            float h = layer == 0 ? 2.16f : 2.32f;
            quads.add(top(frame, texture, x, z, endX, endZ, h, x, z, endX, endZ));
            sides(quads, frame, texture, x, z, endX, endZ, 2, h, false);
        }
        return Java8.copyOf(quads);
    }

    private static List<BakedQuad> torch(Frame frame, Torch t, TextureAtlasSprite sprite) {
        ArrayList<net.minecraft.client.renderer.block.model.BakedQuad> quads = new ArrayList<BakedQuad>(5);
        float x = t.x(), z = t.z();
        quads.add(top(frame, sprite, x-1, z-1, x+1, z+1, t.height(), 7, 6, 9, 8));
        sides(quads, frame, sprite, x-1, z-1, x+1, z+1, Math.max(0,t.height()-10), t.height()+1, true);
        return Java8.copyOf(quads);
    }

    private static BakedQuad top(Frame frame, TextureAtlasSprite sprite, float x, float z, float X, float Z,
                                 float h, float u, float v, float U, float V) {
        return bake(frame, sprite, new Vertex[]{
                new Vertex(x,h,Z,u,V), new Vertex(X,h,Z,U,V),
                new Vertex(X,h,z,U,v), new Vertex(x,h,z,u,v)}, 0);
    }

    private static void sides(List<BakedQuad> out, Frame frame, TextureAtlasSprite sprite,
                              float x, float z, float X, float Z, float low, float high, boolean torch) {
        float pad = torch ? 1 : 0;
        float[][] edges = {{x-pad,Z,X+pad,Z}, {X,Z+pad,X,z-pad}, {X+pad,z,x-pad,z}, {x,z-pad,x,Z+pad}};
        for (float[] e : edges) {
            float u = torch ? 6 : e[0] == e[2] ? Math.min(e[1], e[3]) : Math.min(e[0], e[2]);
            float U = u + Math.abs(e[2]-e[0]) + Math.abs(e[3]-e[1]);
            float v = torch ? 5 : 16-high, V = v + high-low;
            out.add(bake(frame, sprite, new Vertex[]{
                    new Vertex(e[0],low,e[1],u,V), new Vertex(e[2],low,e[3],U,V),
                    new Vertex(e[2],high,e[3],U,v), new Vertex(e[0],high,e[1],u,v)}, 0));
        }
    }

    // ITEM format stores position, white color, atlas UV and a packed signed normal.
    private static BakedQuad bake(Frame frame, TextureAtlasSprite sprite, Vertex[] quad, float inset) {
        EnumFacing face = normal(frame, quad);
        Vertex a = quad[0]; Vertex c = quad[2];
        net.minecraft.util.math.Vec3i normal = face.getDirectionVec();
        if (frame.mirrored()) quad = new Vertex[]{quad[3],quad[2],quad[1],quad[0]};

        int packed = (127*normal.getX() & 255) | ((127*normal.getY() & 255) << 8) | ((127*normal.getZ() & 255) << 16);
        float midU = (a.u()+c.u())/2, midV = (a.v()+c.v())/2;
        int[] data = new int[28];
        int i = 0;
        for (Vertex v : quad) {
            float[] p = frame.vector(v.x()-8, v.y()-8, v.z()-8);
            data[i++] = Float.floatToRawIntBits(.5f + p[0]/16 - inset*normal.getX());
            data[i++] = Float.floatToRawIntBits(.5f + p[1]/16 - inset*normal.getY());
            data[i++] = Float.floatToRawIntBits(.5f + p[2]/16 - inset*normal.getZ());
            data[i++] = -1;
            data[i++] = Float.floatToRawIntBits(sprite.getInterpolatedU(v.u()+Math.signum(midU-v.u())*.008));
            data[i++] = Float.floatToRawIntBits(sprite.getInterpolatedV(v.v()+Math.signum(midV-v.v())*.008));
            data[i++] = packed;
        }
        return new BakedQuad(data, -1, face, sprite, true, DefaultVertexFormats.ITEM);
    }

    static EnumFacing normal(Frame frame, Vertex[] quad) {
        // Reflect the outward normal directly. Only the emitted vertices need reversed winding.
        Vertex a = quad[0]; Vertex b = quad[1]; Vertex c = quad[2];
        float x = b.x()-a.x(), y = b.y()-a.y(), z = b.z()-a.z();
        float X = c.x()-a.x(), Y = c.y()-a.y(), Z = c.z()-a.z();
        float[] n = frame.vector(y*Z-z*Y, z*X-x*Z, x*Y-y*X);
        return EnumFacing.getFacingFromVector(n[0], n[1], n[2]);
    }
}
