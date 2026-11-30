package am2.client.render;

import am2.ArsMagica;
import am2.common.compat.brume.BrumeCompat;
import am2.common.world.BiomeWitchwoodForest;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.vector.Matrix4f;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Volumetric mist over the Witchwood Forest.
 * <p>
 * After the world is drawn, Minecraft's depth buffer is copied into a texture and a full-screen
 * shader marches each pixel's view ray through a slab of mist shaped to the biome. The shape
 * comes from a 64x64 grid of 4x4 block columns around the player (256 blocks across), stored
 * in a small texture: how much each column belongs to the Witchwood, where its floor is, and
 * where the mist stops above the canopy. A tileable 3D noise texture breaks the mist into
 * drifting banks. Nothing is spawned in the world, and the mist is soft against every block
 * and visible from well outside the forest.
 * <p>
 * Turns itself off when the GPU can't do it (no framebuffers, shaders or OpenGL 3.0), when an
 * OptiFine shader pack or OptiFine's Fast Render is on, and when the shader fails to compile.
 * This is the biome's only fog; vanilla distance fog is left alone.
 */
@SideOnly(Side.CLIENT)
public class WitchwoodFogRenderer {

    private static final ResourceLocation VERTEX_SHADER = new ResourceLocation(ArsMagica.MODID, "shaders/witchwood/fog.vsh");
    private static final ResourceLocation FRAGMENT_SHADER = new ResourceLocation(ArsMagica.MODID, "shaders/witchwood/fog.fsh");

    /** Grid columns per side. */
    private static final int GRID = 64;
    /** Blocks per grid column. */
    private static final int COLUMN = 4;
    /** Mist is not marched farther than this; stays inside the grid with a margin. */
    private static final float MAX_DIST = 120f;
    /** Extinction per block inside a full bank. Higher is thicker. */
    private static final float DENSITY = 0.13f;
    /** The shader's noise repeats every 192 blocks on every axis; feet position is wrapped to it. */
    private static final double NOISE_PERIOD = 192.0;
    private static final int NOISE_SIZE = 64;
    /** New grid columns looked up per frame, so walking into fresh terrain never hitches. */
    private static final int COLUMN_BUDGET = 512;
    /** Ticks between retries for columns whose chunks aren't loaded (past render distance). */
    private static final int UNLOADED_RETRY_TICKS = 20;

    /** Pale lavender grey: the mist in full daylight, before leaning toward the fog colour. */
    private static final float MIST_R = 0.70f, MIST_G = 0.66f, MIST_B = 0.74f;

    private boolean broken;
    private int program;
    private int depthFbo = -1, depthTex = -1, gridTex = -1, noiseTex = -1;
    private int depthWidth, depthHeight;
    private boolean depthStencil;
    private boolean checkedBlit;

    /** Packed per column: bit 16 = Witchwood, bits 8-15 = canopy top, bits 0-7 = floor. -1 = not looked up. */
    private final Long2IntOpenHashMap columns = new Long2IntOpenHashMap();
    private World cachedWorld;
    private int gridOriginX = Integer.MIN_VALUE, gridOriginZ = Integer.MIN_VALUE;
    /** Some loaded columns weren't looked up yet because the per-frame budget ran out. */
    private boolean lookupsPending = true;
    /** Some columns are in chunks that aren't loaded, usually beyond the render distance. */
    private boolean waitingOnChunks;
    private long lastChunkRetryTick;
    private boolean anyMist;
    private float slabMinY, slabMaxY;

    private final float[] mask = new float[GRID * GRID];
    private final float[] floorY = new float[GRID * GRID];
    private final float[] ceilY = new float[GRID * GRID];
    private final float[] scratch = new float[GRID * GRID];
    private final ByteBuffer gridPixels = BufferUtils.createByteBuffer(GRID * GRID * 3);
    private final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer invProj = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer invView = BufferUtils.createFloatBuffer(16);
    private final Matrix4f matrix = new Matrix4f();

    private float fogR = 0.18f, fogG = 0.11f, fogB = 0.10f;
    private long lastOptifineCheck;
    private boolean optifineBlocks;
    private boolean optifineChecked;
    private java.lang.reflect.Field optifineShaderPackLoaded;
    private java.lang.reflect.Method optifineIsFastRender;

    public WitchwoodFogRenderer() {
        columns.defaultReturnValue(-1);
    }

    /** Records the final fog colour after every other handler, so the mist blends with the distance. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        fogR = event.getRed();
        fogG = event.getGreen();
        fogB = event.getBlue();
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.getWorld() == cachedWorld) {
            resetGrid(null);
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (broken || !ArsMagica.config.witchwoodFog()) return;
        // Brume draws the Witchwood mist itself from the profile AM2 sends it.
        if (BrumeCompat.isLoaded()) return;

        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        Entity view = mc.getRenderViewEntity();
        if (world == null || view == null) return;
        if (view.isInsideOfMaterial(Material.WATER) || view.isInsideOfMaterial(Material.LAVA)) return;
        if (!supported() || optifineBlocksFog(world.getTotalWorldTime())) return;

        mc.profiler.startSection("am2-witchwood-fog");
        try {
            if (world != cachedWorld) resetGrid(world);

            float partialTicks = event.getPartialTicks();
            double feetX = view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks;
            double feetY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks;
            double feetZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks;

            updateGrid(world, feetX, feetZ, world.getTotalWorldTime());
            if (anyMist) {
                render(mc, world, feetX, feetY, feetZ, partialTicks);
            }
        } catch (Exception e) {
            ArsMagica.LOGGER.error("Witchwood fog failed and has been turned off for this session", e);
            broken = true;
        } finally {
            mc.profiler.endSection();
        }
    }

    // ------------------------------------------------------------------------------------
    // Biome grid
    // ------------------------------------------------------------------------------------

    private void resetGrid(World world) {
        columns.clear();
        cachedWorld = world;
        gridOriginX = gridOriginZ = Integer.MIN_VALUE;
        lookupsPending = true;
        waitingOnChunks = false;
        anyMist = false;
    }

    private void updateGrid(World world, double feetX, double feetZ, long worldTick) {
        int originX = MathHelper.floor(feetX / COLUMN) - GRID / 2;
        int originZ = MathHelper.floor(feetZ / COLUMN) - GRID / 2;
        boolean moved = originX != gridOriginX || originZ != gridOriginZ;
        // Unloaded chunks at the grid edge never load at low render distances, so only check
        // on them once a second instead of rebuilding the grid every frame.
        boolean retryChunks = waitingOnChunks && Math.abs(worldTick - lastChunkRetryTick) >= UNLOADED_RETRY_TICKS;
        if (!moved && !lookupsPending && !retryChunks) return;
        if (retryChunks) lastChunkRetryTick = worldTick;
        gridOriginX = originX;
        gridOriginZ = originZ;

        // Columns far behind the player are never looked at again.
        if (columns.size() > GRID * GRID * 4) columns.clear();

        int budget = COLUMN_BUDGET;
        boolean pending = false;
        boolean unloaded = false;
        for (int gz = 0; gz < GRID; gz++) {
            for (int gx = 0; gx < GRID; gx++) {
                int cx = originX + gx, cz = originZ + gz;
                long key = ((long) cx << 32) | (cz & 0xFFFFFFFFL);
                int packed = columns.get(key);
                if (packed == -1) {
                    if (budget > 0) {
                        packed = lookUpColumn(world, cx * COLUMN + COLUMN / 2, cz * COLUMN + COLUMN / 2);
                        // Unloaded columns are cheap to check, so only real lookups count against the budget.
                        if (packed != -1) {
                            columns.put(key, packed);
                            budget--;
                        } else {
                            unloaded = true;
                        }
                    } else {
                        pending = true;
                    }
                }
                int i = gz * GRID + gx;
                if (packed == -1) {
                    mask[i] = 0f;
                    floorY[i] = 63f;
                    ceilY[i] = 73f;
                } else {
                    mask[i] = (packed >> 16) & 1;
                    floorY[i] = packed & 0xFF;
                    ceilY[i] = (packed >> 8) & 0xFF;
                }
            }
        }
        lookupsPending = pending;
        waitingOnChunks = unloaded;
        buildGridTexture();
    }

    /**
     * Biome, canopy top and forest floor of one column, or -1 if its chunk isn't loaded.
     * The floor is only searched for under the Witchwood; elsewhere the top block stands in for it.
     */
    private static int lookUpColumn(World world, int x, int z) {
        // isBlockLoaded is always true on the client: a chunk that hasn't arrived yet comes back as a
        // blank chunk with no height and a guessed biome, which must not be cached.
        Chunk chunk = world.getChunkProvider().getLoadedChunk(x >> 4, z >> 4);
        if (chunk == null || chunk.isEmpty()) return -1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, 64, z);
        int top = MathHelper.clamp(world.getHeight(x, z), 0, 255);
        // Biomes are per column in 1.12, so the height doesn't matter here.
        if (world.getBiome(pos) != BiomeWitchwoodForest.instance) return (top << 8) | top;
        int floor = top;
        for (int y = top; y > Math.max(0, top - 48); y--) {
            pos.setY(y);
            IBlockState state = world.getBlockState(pos);
            Material material = state.getMaterial();
            if (material.isLiquid()) { floor = y + 1; break; }
            if (!material.blocksMovement() || material == Material.LEAVES || material == Material.WOOD) continue;
            floor = y + 1;
            break;
        }
        floor = MathHelper.clamp(floor, 0, 255);
        return (1 << 16) | (top << 8) | floor;
    }

    private void buildGridTexture() {
        // Soft biome edges: the mist thins out over a dozen blocks instead of stopping at a line.
        boxBlur(mask);
        boxBlur(mask);
        // Ceiling follows the tallest nearby trees, and never sits lower than 10 blocks over the floor.
        maxFilter(ceilY);
        boxBlur(ceilY);
        boxBlur(floorY);

        anyMist = false;
        slabMinY = 255f;
        slabMaxY = 0f;
        gridPixels.clear();
        for (int i = 0; i < GRID * GRID; i++) {
            float ceiling = Math.max(ceilY[i], floorY[i] + 10f);
            if (mask[i] > 0.01f) {
                anyMist = true;
                slabMinY = Math.min(slabMinY, floorY[i] - 2f);
                slabMaxY = Math.max(slabMaxY, ceiling + 4f);
            }
            gridPixels.put((byte) (int) (MathHelper.clamp(mask[i], 0f, 1f) * 255f));
            gridPixels.put((byte) (int) MathHelper.clamp(floorY[i], 0f, 255f));
            gridPixels.put((byte) (int) MathHelper.clamp(ceiling, 0f, 255f));
        }
        gridPixels.flip();
        if (!anyMist) return;

        boolean create = gridTex == -1;
        if (create) gridTex = GL11.glGenTextures();
        GlStateManager.bindTexture(gridTex);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        if (create) {
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB8, GRID, GRID, 0, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, gridPixels);
        } else {
            GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, GRID, GRID, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, gridPixels);
        }
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    /** 3x3 box blur in place, clamped at the grid edges. */
    private void boxBlur(float[] values) {
        for (int z = 0; z < GRID; z++) {
            for (int x = 0; x < GRID; x++) {
                float sum = 0f;
                for (int dx = -1; dx <= 1; dx++) sum += values[z * GRID + clampIndex(x + dx)];
                scratch[z * GRID + x] = sum / 3f;
            }
        }
        for (int z = 0; z < GRID; z++) {
            for (int x = 0; x < GRID; x++) {
                float sum = 0f;
                for (int dz = -1; dz <= 1; dz++) sum += scratch[clampIndex(z + dz) * GRID + x];
                values[z * GRID + x] = sum / 3f;
            }
        }
    }

    /** 3x3 maximum in place, clamped at the grid edges. */
    private void maxFilter(float[] values) {
        for (int z = 0; z < GRID; z++) {
            for (int x = 0; x < GRID; x++) {
                float best = values[z * GRID + x];
                for (int dz = -1; dz <= 1; dz++)
                    for (int dx = -1; dx <= 1; dx++)
                        best = Math.max(best, values[clampIndex(z + dz) * GRID + clampIndex(x + dx)]);
                scratch[z * GRID + x] = best;
            }
        }
        System.arraycopy(scratch, 0, values, 0, values.length);
    }

    private static int clampIndex(int i) {
        return i < 0 ? 0 : i >= GRID ? GRID - 1 : i;
    }

    // ------------------------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------------------------

    private void render(Minecraft mc, World world, double feetX, double feetY, double feetZ, float partialTicks) {
        if (program == 0) program = createProgram(mc);
        if (program == 0) return;

        // Camera matrices as the world was drawn, read before any state here changes.
        if (!readInverse(GL11.GL_PROJECTION_MATRIX, invProj) || !readInverse(GL11.GL_MODELVIEW_MATRIX, invView)) return;

        Framebuffer fb = mc.getFramebuffer();
        if (!copyDepth(fb)) return;
        if (noiseTex == -1) noiseTex = createNoiseTexture();

        // Mist is pale by day, dim at night and in storms, and leans a little toward the fog colour.
        float light = 0.15f + 0.85f * world.getSunBrightness(partialTicks);
        float mistR = MIST_R * light * 0.75f + fogR * 0.25f;
        float mistG = MIST_G * light * 0.75f + fogG * 0.25f;
        float mistB = MIST_B * light * 0.75f + fogB * 0.25f;
        float farPlane = mc.gameSettings.renderDistanceChunks * 16f;

        GL20.glUseProgram(program);
        GL20.glUniform1i(uniform("depthTex"), 2);
        GL20.glUniform1i(uniform("gridTex"), 3);
        GL20.glUniform1i(uniform("noiseTex"), 4);
        GL20.glUniformMatrix4(uniform("invProj"), false, invProj);
        GL20.glUniformMatrix4(uniform("invView"), false, invView);
        GL20.glUniform2f(uniform("depthTexSize"), depthWidth, depthHeight);
        GL20.glUniform1f(uniform("feetY"), (float) feetY);
        GL20.glUniform2f(uniform("gridOffset"), (float) (feetX - gridOriginX * COLUMN), (float) (feetZ - gridOriginZ * COLUMN));
        GL20.glUniform1f(uniform("gridSize"), GRID * COLUMN);
        GL20.glUniform3f(uniform("noiseOffset"), (float) wrap(feetX), (float) wrap(feetY), (float) wrap(feetZ));
        GL20.glUniform1f(uniform("time"), (float) ((world.getTotalWorldTime() % 2_400_000L) + partialTicks));
        GL20.glUniform3f(uniform("mistColor"), mistR, mistG, mistB);
        GL20.glUniform1f(uniform("density"), DENSITY);
        GL20.glUniform1f(uniform("maxDist"), Math.min(MAX_DIST, farPlane));
        GL20.glUniform2f(uniform("slabY"), slabMinY, slabMaxY);

        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 2);
        GlStateManager.bindTexture(depthTex);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 3);
        GlStateManager.bindTexture(gridTex);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 4);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, noiseTex);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);

        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.disableFog();
        GlStateManager.enableBlend();
        // scene * (light that gets through) + mist; destination alpha is left alone.
        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        buffer.pos(-1, -1, 0).endVertex();
        buffer.pos(1, -1, 0).endVertex();
        buffer.pos(1, 1, 0).endVertex();
        buffer.pos(-1, 1, 0).endVertex();
        tessellator.draw();

        GL20.glUseProgram(0);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 2);
        GlStateManager.bindTexture(0);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 3);
        GlStateManager.bindTexture(0);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 4);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);

        // Restore all four factors: plain blendFunc would leave GlStateManager's cached alpha
        // factors out of step with the real GL state.
        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
    }

    /** Reads a GL matrix and stores its inverse in {@code out}. False if it can't be inverted. */
    private boolean readInverse(int glMatrix, FloatBuffer out) {
        matrixBuffer.clear();
        GL11.glGetFloat(glMatrix, matrixBuffer);
        matrix.load(matrixBuffer);
        if (Matrix4f.invert(matrix, matrix) == null) return false;
        out.clear();
        matrix.store(out);
        out.flip();
        return true;
    }

    private int uniform(String name) {
        return GL20.glGetUniformLocation(program, name);
    }

    private static double wrap(double v) {
        return v - Math.floor(v / NOISE_PERIOD) * NOISE_PERIOD;
    }

    /**
     * Copies Minecraft's depth buffer (a renderbuffer the shader can't read) into a texture.
     * Returns false and turns the fog off if the copy isn't possible on this GPU.
     */
    private boolean copyDepth(Framebuffer fb) {
        int w = fb.framebufferTextureWidth, h = fb.framebufferTextureHeight;
        boolean stencil = fb.isStencilEnabled();
        if (depthFbo == -1 || w != depthWidth || h != depthHeight || stencil != depthStencil) {
            if (!createDepthTarget(w, h, stencil)) {
                fb.bindFramebuffer(false);
                return false;
            }
        }

        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fb.framebufferObject);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, depthFbo);
        GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        if (!checkedBlit) {
            checkedBlit = true;
            int error = GL11.glGetError();
            if (error != GL11.GL_NO_ERROR) {
                ArsMagica.LOGGER.warn("Witchwood fog can't copy the depth buffer on this GPU (GL error {}); turning it off", error);
                broken = true;
                fb.bindFramebuffer(false);
                return false;
            }
        }
        fb.bindFramebuffer(false);
        return true;
    }

    private boolean createDepthTarget(int w, int h, boolean stencil) {
        if (depthTex == -1) depthTex = GL11.glGenTextures();
        if (depthFbo == -1) depthFbo = GL30.glGenFramebuffers();
        depthWidth = w;
        depthHeight = h;
        depthStencil = stencil;
        checkedBlit = false;

        GlStateManager.bindTexture(depthTex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_COMPARE_MODE, GL11.GL_NONE);
        // Same format as Minecraft's depth renderbuffer, which a depth blit requires.
        if (stencil) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_DEPTH24_STENCIL8, w, h, 0, GL30.GL_DEPTH_STENCIL, GL30.GL_UNSIGNED_INT_24_8, (ByteBuffer) null);
        } else {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24, w, h, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
        }
        GlStateManager.bindTexture(0);

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, depthFbo);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_STENCIL_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,
                stencil ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, depthTex, 0);
        GL11.glDrawBuffer(GL11.GL_NONE);
        GL11.glReadBuffer(GL11.GL_NONE);
        int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
        if (status != GL30.GL_FRAMEBUFFER_COMPLETE) {
            ArsMagica.LOGGER.warn("Witchwood fog depth target is incomplete (status {}); turning it off", status);
            broken = true;
            return false;
        }
        return true;
    }

    /** Tileable fractal value noise, 64 texels on each side, three octaves. */
    private static int createNoiseTexture() {
        int n = NOISE_SIZE;
        float[] volume = new float[n * n * n];
        Random rand = new Random(0x5EEDF06L);
        int[] periods = {4, 8, 16};
        float[] weights = {0.55f, 0.30f, 0.15f};
        for (int o = 0; o < periods.length; o++) {
            int p = periods[o];
            float[] lattice = new float[p * p * p];
            for (int i = 0; i < lattice.length; i++) lattice[i] = rand.nextFloat();
            for (int z = 0; z < n; z++) {
                float fz = (float) z * p / n;
                int z0 = (int) fz, z1 = (z0 + 1) % p;
                float tz = smooth(fz - z0);
                for (int y = 0; y < n; y++) {
                    float fy = (float) y * p / n;
                    int y0 = (int) fy, y1 = (y0 + 1) % p;
                    float ty = smooth(fy - y0);
                    for (int x = 0; x < n; x++) {
                        float fx = (float) x * p / n;
                        int x0 = (int) fx, x1 = (x0 + 1) % p;
                        float tx = smooth(fx - x0);
                        float c00 = lerp(lattice[(z0 * p + y0) * p + x0], lattice[(z0 * p + y0) * p + x1], tx);
                        float c10 = lerp(lattice[(z0 * p + y1) * p + x0], lattice[(z0 * p + y1) * p + x1], tx);
                        float c01 = lerp(lattice[(z1 * p + y0) * p + x0], lattice[(z1 * p + y0) * p + x1], tx);
                        float c11 = lerp(lattice[(z1 * p + y1) * p + x0], lattice[(z1 * p + y1) * p + x1], tx);
                        volume[(z * n + y) * n + x] += weights[o] * lerp(lerp(c00, c10, ty), lerp(c01, c11, ty), tz);
                    }
                }
            }
        }
        float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
        for (float v : volume) { min = Math.min(min, v); max = Math.max(max, v); }
        ByteBuffer pixels = BufferUtils.createByteBuffer(volume.length);
        for (float v : volume) pixels.put((byte) (int) ((v - min) / (max - min) * 255f));
        pixels.flip();

        int id = GL11.glGenTextures();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + 4);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, id);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL12.GL_TEXTURE_WRAP_R, GL11.GL_REPEAT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL12.glTexImage3D(GL12.GL_TEXTURE_3D, 0, GL11.GL_LUMINANCE8, n, n, n, 0, GL11.GL_LUMINANCE, GL11.GL_UNSIGNED_BYTE, pixels);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        return id;
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private int createProgram(Minecraft mc) {
        try {
            int vertex = compile(mc, GL20.GL_VERTEX_SHADER, VERTEX_SHADER);
            int fragment = compile(mc, GL20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER);
            int id = GL20.glCreateProgram();
            GL20.glAttachShader(id, vertex);
            GL20.glAttachShader(id, fragment);
            GL20.glLinkProgram(id);
            GL20.glDeleteShader(vertex);
            GL20.glDeleteShader(fragment);
            if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                throw new IllegalStateException("link failed: " + GL20.glGetProgramInfoLog(id, 8192));
            }
            return id;
        } catch (Exception e) {
            ArsMagica.LOGGER.error("Witchwood fog shader failed to load; turning it off", e);
            broken = true;
            return 0;
        }
    }

    private static int compile(Minecraft mc, int type, ResourceLocation location) throws Exception {
        String source;
        try (InputStream in = mc.getResourceManager().getResource(location).getInputStream()) {
            source = IOUtils.toString(in, StandardCharsets.UTF_8);
        }
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, source);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String log = GL20.glGetShaderInfoLog(id, 8192);
            GL20.glDeleteShader(id);
            throw new IllegalStateException(location + " failed to compile: " + log);
        }
        return id;
    }

    private static boolean supported() {
        return OpenGlHelper.isFramebufferEnabled()
                && OpenGlHelper.shadersSupported
                && GLContext.getCapabilities().OpenGL30;
    }

    /**
     * OptiFine settings that break the fog: shader packs replace the world framebuffer, and Fast
     * Render draws the world in a way the depth copy can't read, so either would give nonsense.
     */
    private boolean optifineBlocksFog(long worldTick) {
        if (!optifineChecked) {
            optifineChecked = true;
            try {
                optifineShaderPackLoaded = Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded");
            } catch (Throwable ignored) {
                optifineShaderPackLoaded = null; // no OptiFine, or a version without shaders
            }
            try {
                // OptiFine's Config class lives in the default package in 1.12.2.
                optifineIsFastRender = Class.forName("Config").getMethod("isFastRender");
            } catch (Throwable ignored) {
                optifineIsFastRender = null;
            }
        }
        if (optifineShaderPackLoaded == null && optifineIsFastRender == null) return false;
        if (Math.abs(worldTick - lastOptifineCheck) < 20) return optifineBlocks;
        lastOptifineCheck = worldTick;
        boolean blocks = false;
        try {
            if (optifineShaderPackLoaded != null) blocks = optifineShaderPackLoaded.getBoolean(null);
            if (!blocks && optifineIsFastRender != null) blocks = (Boolean) optifineIsFastRender.invoke(null);
        } catch (Throwable ignored) {
            blocks = false;
        }
        optifineBlocks = blocks;
        return optifineBlocks;
    }
}
