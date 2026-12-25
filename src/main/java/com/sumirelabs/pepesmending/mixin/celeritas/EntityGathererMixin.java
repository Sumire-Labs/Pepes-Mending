package com.sumirelabs.pepesmending.mixin.celeritas;

import java.util.List;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;

/**
 * Makes every frame a bit faster, more so with a high render distance.
 * <p>
 * To find the entities to draw, Celeritas went through all loaded chunks and through all sections of those that ever had
 * an entity. The world has the same entities in one list.
 */
@Pseudo
@Mixin(targets = "org.taumc.celeritas.impl.render.entity.EntityGatherer", remap = false)
public abstract class EntityGathererMixin {

    @Shadow @Final private List<Entity>[] entityLists;
    @Shadow @Final private Consumer<Entity> addEntity;

    @Inject(method = "getLoadedEntityList", at = @At("HEAD"), cancellable = true)
    private void pepesmending$readEntityList(WorldClient world, CallbackInfoReturnable<List<Entity>[]> cir) {
        ChunkProviderClient chunks = world.getChunkProvider();
        for (Entity entity : world.loadedEntityList) {
            // An unloaded chunk leaves its entities in the list until the next tick.
            if (entity.addedToChunk && chunks.getLoadedChunk(entity.chunkCoordX, entity.chunkCoordZ) != null) {
                addEntity.accept(entity);
            }
        }
        cir.setReturnValue(entityLists);
    }

}
