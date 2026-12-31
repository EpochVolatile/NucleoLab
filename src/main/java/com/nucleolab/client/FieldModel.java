package com.nucleolab.client;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.NucleoLab;
import com.nucleolab.machine.ArcSection.Strip;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.*;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.*;
import org.joml.Vector3f;

/** The field shell has over 74,000 oriented states. F3+T must not build four copies
 * of every face while the previous atlas and all its meshes are still live. */
record FieldModel(List<Strip> strips) implements IUnbakedGeometry<FieldModel> {
    static void register(ModelEvent.RegisterGeometryLoaders event) {
        IGeometryLoader<FieldModel> reader = (json, context) -> {
            String key = json.get("profile").getAsString();
            var strips = NucleoLab.FIELD_SECTION.get().profiles().get(key);
            if (strips == null) throw new JsonParseException("Unknown field profile " + key);
            return new FieldModel(strips);
        };
        event.register(NucleoLab.id("field"), reader);
    }

    @Override public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
            Function<Material, TextureAtlasSprite> getter, ModelState state, ItemOverrides overrides) {
        var hint = context.getRenderTypeHint();
        var layers = hint == null ? RenderTypeGroup.EMPTY : context.getRenderType(hint);
        var base = IModelBuilder.of(context.useAmbientOcclusion(), context.useBlockLight(), context.isGui3d(),
                context.getTransforms(), overrides, getter.apply(context.getMaterial("particle")), layers).build();
        if (!context.getRootTransform().isIdentity())
            state = UnbakedGeometryHelper.composeRootTransformIntoModelState(state, context.getRootTransform());
        // Resolve materials now. Holding on to the baker or its getter pins the whole reload.
        var sprites = new TextureAtlasSprite[strips.size()];
        for (int i = 0; i < sprites.length; i++)
            sprites[i] = getter.apply(context.getMaterial(strips.get(i).surface()));
        return new Shell(base, strips, state, sprites);
    }

    private static final class Shell extends BakedModelWrapper<BakedModel> {
        private final List<Strip> strips;
        private final ModelState rotation;
        private final TextureAtlasSprite[] sprites;
        private volatile List<BakedQuad> quads;

        Shell(BakedModel base, List<Strip> strips, ModelState rotation, TextureAtlasSprite[] sprites) {
            super(base);
            this.strips = strips;
            this.rotation = rotation;
            this.sprites = sprites;
        }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random,
                ModelData data, RenderType layer) {
            return getQuads(state, side, random);
        }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
            if (side != null) return List.of();
            var ready = quads;
            return ready != null ? ready : bakeOnce();
        }

        // Chunk renderers may request a given orientation concurrently. The model
        // and its cache belong only to this atlas generation.
        private synchronized List<BakedQuad> bakeOnce() {
            if (quads != null) return quads;
            var result = new ArrayList<BakedQuad>(6 * strips.size());
            for (int i = 0; i < strips.size(); i++) {
                var part = strips.get(i);
                var faces = new EnumMap<Direction, BlockElementFace>(Direction.class);
                for (var side : Direction.values())
                    faces.put(side, new BlockElementFace(null, -1, "#" + part.surface(), new BlockFaceUV(null, 0)));
                var element = new BlockElement(new Vector3f(part.x(), part.y(), part.z()),
                        new Vector3f(part.x2(), part.y2(), part.z2()), faces, null, true);
                for (var side : faces.keySet())
                    result.add(UnbakedGeometryHelper.bakeElementFace(element, faces.get(side), sprites[i], side, rotation));
            }
            return quads = List.copyOf(result);
        }

        @Override public BakedModel applyTransform(ItemDisplayContext type, PoseStack pose, boolean left) {
            originalModel.applyTransform(type, pose, left);
            return this;
        }

        @Override public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return List.of(this);
        }
    }
}
