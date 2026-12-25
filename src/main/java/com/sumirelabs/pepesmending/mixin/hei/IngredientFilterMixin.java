package com.sumirelabs.pepesmending.mixin.hei;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import mezz.jei.gui.ingredients.IIngredientListElement;
import mezz.jei.ingredients.IngredientFilter;
import mezz.jei.ingredients.group.CollapsedGroupIngredient;

/**
 * Makes screens with the item list faster.
 * <p>
 * Both page buttons ask for the size of the list in every frame, and each time HEI went through all of its items. The
 * size only changes with the list itself or when a group is opened or closed.
 */
@Mixin(value = IngredientFilter.class, remap = false)
public abstract class IngredientFilterMixin {

    @Unique private List<IIngredientListElement> pepesmending$counted;
    @Unique private CollapsedGroupIngredient[] pepesmending$groups;
    @Unique private boolean[] pepesmending$expanded;
    @Unique private int pepesmending$size;

    @Shadow
    public abstract List<IIngredientListElement> getCollapsedIngredientList();

    @WrapMethod(method = "collapsedSize")
    private int pepesmending$countOnlyChanges(Operation<Integer> original) {
        List<IIngredientListElement> collapsed = getCollapsedIngredientList();
        boolean changed = collapsed != pepesmending$counted;
        if (changed) {
            List<CollapsedGroupIngredient> groups = new ArrayList<>();
            for (IIngredientListElement<?> element : collapsed) {
                if (element instanceof CollapsedGroupIngredient) groups.add((CollapsedGroupIngredient) element);
            }
            pepesmending$groups = groups.toArray(new CollapsedGroupIngredient[0]);
            pepesmending$expanded = new boolean[groups.size()];
            pepesmending$counted = collapsed;
        }
        for (int i = 0; i < pepesmending$groups.length; i++) {
            boolean expanded = pepesmending$groups[i].isExpanded();
            changed |= expanded != pepesmending$expanded[i];
            pepesmending$expanded[i] = expanded;
        }
        if (changed) pepesmending$size = original.call();
        return pepesmending$size;
    }

}
