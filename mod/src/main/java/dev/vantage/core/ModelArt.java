package dev.vantage.core;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * The pictures of the 3D models on paper (textures/gui/model, rendered by design/models): one per module and per page. Each is kept in
 * halved sizes, so a model is as smooth as an icon as it is across half the screen, and pictures nobody looks at are let go again.
 */
public final class ModelArt {
    private static final int SIZE = 512, LEVELS = 4, KEEP = 32;
    private static final long REST_MS = 3000;

    private static final class Art {
        final Identifier[] level = new Identifier[LEVELS];
        long used;
    }

    private static final Map<String, Art> LOADED = new HashMap<>();
    private static final Set<String> MISSING = new HashSet<>();

    /** The file name of a module's model: "3D Hand" is 3d_hand. */
    public static String slug(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }

    /** The model of a module, or its category's when it has none of its own. */
    public static String of(Module m) {
        String s = slug(m.name);
        return exists(s) ? s : m.category.name().toLowerCase(Locale.ROOT);
    }

    public static boolean exists(String name) {
        if (LOADED.containsKey(name)) return true;
        if (MISSING.contains(name)) return false;
        if (ModelArt.class.getResource(path(name)) != null) return true;
        MISSING.add(name);
        return false;
    }

    private static String path(String name) {
        return "/assets/vantage/textures/gui/model/" + name + ".png";
    }

    /** The texture to draw at this many real pixels across, or null when there is no such model. */
    static Identifier texture(String name, float pixels) {
        Art a = LOADED.get(name);
        if (a == null) {
            if (!exists(name)) return null;
            tidy();
            a = load(name);
            if (a == null) { MISSING.add(name); return null; }
            LOADED.put(name, a);
        }
        a.used = System.currentTimeMillis();
        int l = 0;
        while (l < LEVELS - 1 && SIZE >> l + 1 >= pixels) l++;
        return a.level[l];
    }

    private static Art load(String name) {
        try (InputStream in = ModelArt.class.getResourceAsStream(path(name))) {
            if (in == null) return null;
            Art a = new Art();
            NativeImage img = NativeImage.read(in);
            for (int l = 0; l < LEVELS; l++) {
                NativeImage next = l + 1 < LEVELS ? half(img) : null;
                Identifier id = Identifier.fromNamespaceAndPath("vantage", "model/" + name + "_" + l);
                Minecraft.getInstance().getTextureManager().register(id, new Smooth(id, img));
                a.level[l] = id;
                img = next;
            }
            return a;
        } catch (Exception e) {
            Vantage.LOG.warn("Model {} can't be drawn: {}", name, e.toString());
            return null;
        }
    }

    /** Half the size: every pixel the mean of four, weighted by how solid they are, so edges keep their colour. */
    private static NativeImage half(NativeImage from) {
        int w = from.getWidth() / 2, h = from.getHeight() / 2;
        NativeImage out = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++)
            out.setPixel(x, y, mean(from.getPixel(2 * x, 2 * y), from.getPixel(2 * x + 1, 2 * y), from.getPixel(2 * x, 2 * y + 1), from.getPixel(2 * x + 1, 2 * y + 1)));
        return out;
    }

    static int mean(int... argb) {
        int a = 0, r = 0, g = 0, b = 0;
        for (int c : argb) {
            int k = c >>> 24;
            a += k;
            r += (c >> 16 & 255) * k;
            g += (c >> 8 & 255) * k;
            b += (c & 255) * k;
        }
        return a == 0 ? 0 : a / argb.length << 24 | r / a << 16 | g / a << 8 | b / a;
    }

    /** Lets go of pictures that have not been drawn for a while once there are many. */
    private static void tidy() {
        if (LOADED.size() < KEEP) return;
        long now = System.currentTimeMillis();
        LOADED.values().removeIf(a -> {
            if (now - a.used < REST_MS) return false;
            for (Identifier id : a.level) Minecraft.getInstance().getTextureManager().release(id);
            return true;
        });
    }

    private static final class Smooth extends DynamicTexture {
        Smooth(Identifier id, NativeImage img) {
            super(id::toString, img);
            sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }
    }

    private ModelArt() {}
}
