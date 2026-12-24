package com.sumirelabs.pepesmending.mixin.arsmagica2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.google.common.base.Optional;

import am2.common.entity.EntityBoundArrow;

/** Fixes the Bound Bow, which couldn't shoot. Its arrows start with a spell of null, which is not allowed. */
@Mixin(EntityBoundArrow.class)
public abstract class EntityBoundArrowMixin {

    @Redirect(
        method = "entityInit",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/common/base/Optional;of(Ljava/lang/Object;)Lcom/google/common/base/Optional;",
            remap = false))
    private Optional<Object> pepesmending$startWithoutSpell(Object spell) {
        return Optional.fromNullable(spell);
    }

}
