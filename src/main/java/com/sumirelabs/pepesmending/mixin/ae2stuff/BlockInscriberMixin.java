package com.sumirelabs.pepesmending.mixin.ae2stuff;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import scala.collection.immutable.List;

/**
 * Makes the Advanced Inscriber work with models that have openings and a front.
 * <p>
 * AE2 Stuff draws it as a plain cube with the same texture on each side, so it is opaque and has no direction. Resource
 * packs such as ModernityExtra make it look like AE2's inscriber. The game then still leaves out the sides of blocks
 * next to it, so that one can look into them, and the front always faces north.
 */
@Pseudo
@Mixin(targets = "net.bdew.ae2stuff.machines.inscriber.BlockInscriber$", remap = false)
public abstract class BlockInscriberMixin extends Block {

    protected BlockInscriberMixin(Material material) {
        super(material);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    /** Blocks light as before, like stairs do. Otherwise, placed inscribers would leave dark spots in the world. */
    @Override
    public int getLightOpacity(IBlockState state) {
        return 255;
    }

    /** There is no light in the block itself, so its inside is as bright as what surrounds it. */
    @Override
    public boolean getUseNeighborBrightness(IBlockState state) {
        return true;
    }

    /** The block is created before the fields of this class would be, so this has to be a property that exists. */
    @ModifyReturnValue(method = "getProperties", at = @At("RETURN"))
    private List<IProperty<?>> pepesmending$addFacing(List<IProperty<?>> properties) {
        return properties.$colon$colon(BlockHorizontal.FACING);
    }

    /** getMetaFromState. The first bit is in use. North is 0, because that is how placed inscribers look so far. */
    @ModifyReturnValue(method = "func_176201_c", at = @At("RETURN"))
    private int pepesmending$saveFacing(int meta, IBlockState state) {
        return meta | (state.getValue(BlockHorizontal.FACING).getHorizontalIndex() + 2 & 3) << 1;
    }

    /** getStateFromMeta */
    @ModifyReturnValue(method = "func_176203_a", at = @At("RETURN"))
    private IBlockState pepesmending$loadFacing(IBlockState state, int meta) {
        return state.withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex((meta >> 1) + 2));
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY,
        float hitZ, int meta, EntityLivingBase placer) {
        return super.getStateForPlacement(world, pos, side, hitX, hitY, hitZ, meta, placer)
            .withProperty(BlockHorizontal.FACING, placer.getHorizontalFacing().getOpposite());
    }

}
