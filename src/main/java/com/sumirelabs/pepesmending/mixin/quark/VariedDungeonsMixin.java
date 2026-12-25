package com.sumirelabs.pepesmending.mixin.quark;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import vazkii.quark.world.feature.VariedDungeons;

/**
 * Moves dungeons so that they stay inside the chunks that are being generated.
 * <p>
 * A dungeon starts at a random position and is up to 25 blocks long, so it often reached into chunks that didn't exist
 * yet and had to be generated too.
 */
@Mixin(value = VariedDungeons.class, remap = false)
public abstract class VariedDungeonsMixin {

    @ModifyVariable(
        method = "placeDungeonAt",
        argsOnly = true,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/structure/template/Template;getSize()Lnet/minecraft/util/math/BlockPos;",
            remap = true))
    private BlockPos pepesmending$moveInwards(BlockPos start, @Local Template template,
        @Local PlacementSettings settings) {
        BlockPos size = template.getSize();
        BlockPos end = Template
            .transformedBlockPos(settings, new BlockPos(size.getX() - 1, 0, size.getZ() - 1));
        return start.add(
            pepesmending$move(start.getX(), end.getX()),
            0,
            pepesmending$move(start.getZ(), end.getZ()));
    }

    /**
     * How far to move so that everything lies within the two chunks around the start, which is 8 to 23 blocks into them.
     * Their outermost blocks stay free, because placing a block there also looks at the next chunk.
     */
    @Unique
    private static int pepesmending$move(int start, int length) {
        int inside = Math.floorMod(start - 8, 16) + 8;
        return MathHelper.clamp(inside, 1 - Math.min(0, length), 30 - Math.max(0, length)) - inside;
    }

}
