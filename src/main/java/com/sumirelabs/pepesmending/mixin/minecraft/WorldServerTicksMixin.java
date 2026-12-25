package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.Iterator;
import java.util.TreeSet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.minecraft.PendingTicks;

import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/** Makes saving and unloading chunks faster. For each chunk, Minecraft searched the block ticks of the whole world. */
@Mixin(WorldServer.class)
public abstract class WorldServerTicksMixin {

    @ModifyExpressionValue(method = "<init>", at = @At(value = "NEW", target = "()Ljava/util/TreeSet;"))
    private TreeSet<NextTickListEntry> pepesmending$sortByChunk(TreeSet<NextTickListEntry> original) {
        return new PendingTicks();
    }

    @WrapOperation(
        method = "getPendingBlockUpdates(Lnet/minecraft/world/gen/structure/StructureBoundingBox;Z)Ljava/util/List;",
        at = @At(value = "INVOKE", target = "Ljava/util/TreeSet;iterator()Ljava/util/Iterator;", remap = false))
    private Iterator<NextTickListEntry> pepesmending$onlyTheseChunks(TreeSet<NextTickListEntry> ticks,
        Operation<Iterator<NextTickListEntry>> original, StructureBoundingBox box, boolean remove) {
        return ticks instanceof PendingTicks pending ? pending.iterator(box) : original.call(ticks);
    }

}
