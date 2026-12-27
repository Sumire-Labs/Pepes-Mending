package com.sumirelabs.pepesmending.minecraft;

import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

import com.sumirelabs.pepesmending.Reference;
import com.sumirelabs.pepesmending.mixin.minecraft.ActiveRenderInfoAccessor;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

/**
 * The view that the blocks of the current frame were drawn with.
 * <p>
 * Celeritas draws blocks with the matrix from the start of the frame, everything else is drawn with OpenGL's current
 * one. A renderer that doesn't put the matrix back after moving it therefore shifts the contents of pipes and machines,
 * but not the blocks around them.
 */
public final class FrameView {

    private static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    /**
     * Reading the matrix makes the graphics driver wait, so it's only compared once in a while. Block entities are drawn
     * twice per frame, first the solid and then the translucent parts. An odd number checks both in turn.
     */
    private static final int CHECK_INTERVAL = 61;
    /** How many frames to look for the entity that moves the matrix. */
    private static final int SEARCH_FRAMES = 200;
    /** Only one of this many block entities is checked. A prime number, so that all of them get their turn. */
    private static final int BLOCKS_PER_CHECK = 997;
    /** Rounding stays far below this. The unit is blocks, for something 16 blocks away. */
    private static final float TOLERANCE = 0.01F;

    private static final FloatBuffer VIEW = GLAllocation.createDirectFloatBuffer(16);
    private static final FloatBuffer CURRENT = GLAllocation.createDirectFloatBuffer(16);

    private static double cameraX, cameraY, cameraZ;
    private static boolean known;

    private static int untilCheck = CHECK_INTERVAL;
    private static int searchFrames;
    private static boolean reported, reportedCamera;

    private static final Set<Class<?>> REPORTED_BLOCKS = new HashSet<>();
    private static int untilBlockCheck = BLOCKS_PER_CHECK;
    private static Class<?> previousBlock;

    private FrameView() {}

    /** Call when blocks are drawn. */
    public static void remember(Entity camera, double partialTicks) {
        cameraX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
        cameraY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
        cameraZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
        FloatBuffer view = ActiveRenderInfoAccessor.pepesmending$getModelview();
        for (int i = 0; i < 16; i++) VIEW.put(i, view.get(i));
        known = true;
    }

    /** Call before block entities are drawn. */
    public static void restore() {
        if (!known) return;
        if (searchFrames > 0) searchFrames--;
        else if (!reported && --untilCheck <= 0) {
            untilCheck = CHECK_INTERVAL;
            float shift = shift();
            if (shift > TOLERANCE) {
                reported = true;
                searchFrames = SEARCH_FRAMES;
                LOGGER.warn("Something shifted the contents of blocks by up to {} blocks, putting them back", shift);
            }
        }
        if (!reportedCamera && cameraShift() > TOLERANCE) {
            reportedCamera = true;
            LOGGER.warn("The camera moved by {} blocks while drawing, using its old position", cameraShift());
        }

        previousBlock = null;
        load();
    }

    /** Call before drawing each block entity, so that none of them can shift the next one. */
    public static void beforeBlock(TileEntity block) {
        if (!known) return;
        if (--untilBlockCheck <= 0) {
            untilBlockCheck = BLOCKS_PER_CHECK;
            if (previousBlock != null) {
                float shift = shift();
                if (shift > TOLERANCE && REPORTED_BLOCKS.add(previousBlock)) {
                    LOGGER.warn(
                        "Drawing {} shifted the next block by up to {} blocks, putting it back",
                        previousBlock.getName(),
                        shift);
                }
            }
        }
        previousBlock = block.getClass();
        load();
    }

    /** Call after drawing an entity. Names the first one that moved the matrix, if something is known to do so. */
    public static void afterEntity(Entity entity) {
        if (searchFrames <= 0) return;
        float shift = shift();
        if (shift <= TOLERANCE) return;
        searchFrames = 0;
        LOGGER.warn("The contents were shifted by drawing {} ({} blocks)", entity.getClass().getName(), shift);
    }

    private static void load() {
        TileEntityRendererDispatcher.staticPlayerX = cameraX;
        TileEntityRendererDispatcher.staticPlayerY = cameraY;
        TileEntityRendererDispatcher.staticPlayerZ = cameraZ;
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadMatrix(VIEW);
    }

    private static float shift() {
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, CURRENT);
        float turned = 0, moved = 0;
        for (int i = 0; i < 12; i++) turned = Math.max(turned, Math.abs(CURRENT.get(i) - VIEW.get(i)));
        for (int i = 12; i < 15; i++) moved = Math.max(moved, Math.abs(CURRENT.get(i) - VIEW.get(i)));
        return turned * 16 + moved;
    }

    private static double cameraShift() {
        return Math.abs(TileEntityRendererDispatcher.staticPlayerX - cameraX)
            + Math.abs(TileEntityRendererDispatcher.staticPlayerY - cameraY)
            + Math.abs(TileEntityRendererDispatcher.staticPlayerZ - cameraZ);
    }

}
