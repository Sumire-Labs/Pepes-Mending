package com.sumirelabs.pepesmending.mixin.opencomputers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import li.cil.oc.util.RTree;
import scala.Option;
import scala.Some;

/**
 * Fixes errors and lost devices in very large wireless networks.
 * <p>
 * OpenComputers sorts the devices into a tree. When there are many of them, removing one can split the top of the tree
 * in two. Adding one puts a new top above both halves, but removing one failed and lost a half.
 */
@Mixin(value = RTree.class, remap = false)
public abstract class RTreeMixin<Data> {

    @Shadow private RTree<Data>.NonLeaf root;

    @WrapOperation(
        method = "remove",
        at = @At(
            value = "INVOKE",
            target = "Lli/cil/oc/util/RTree$NonLeaf;remove(Lli/cil/oc/util/RTree$Node;)Lscala/Option;"))
    @SuppressWarnings("unchecked")
    private Option<RTree<Data>.Node> pepesmending$keepBothHalves(RTree<Data>.NonLeaf top, RTree<Data>.Node device,
        Operation<Option<RTree<Data>.Node>> original) {
        Option<RTree<Data>.Node> change = original.call(top, device);
        if (change.isEmpty() || change.get() == device || change.get() == top) return change;
        root = ((RTree<Data>) (Object) this).new NonLeaf();
        root.children().add(change.get());
        root.children().add(top);
        return new Some<>(device);
    }

}
