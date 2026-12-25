package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.mekanism.ExtraTick;

import mekanism.common.concurrent.TaskExecutor;
import mekanism.common.util.concurrent.Action;
import mekanism.common.util.concurrent.ActionExecutor;

/** Does the work of a machine at once during an {@link ExtraTick}. */
@Mixin(value = TaskExecutor.class, remap = false)
public abstract class TaskExecutorMixin {

    @Inject(method = "addMachineTask", at = @At("HEAD"), cancellable = true)
    private void pepesmending$runNow(Action action, CallbackInfoReturnable<ActionExecutor> cir) {
        if (!ExtraTick.isRunning()) return;
        ActionExecutor task = new ActionExecutor(action);
        task.run();
        cir.setReturnValue(task);
    }

    @Inject(method = "addSyncTask", at = @At("HEAD"), cancellable = true)
    private void pepesmending$runInThisTick(Action action, CallbackInfo ci) {
        if (!ExtraTick.isRunning()) return;
        ExtraTick.follow(new ActionExecutor(action));
        ci.cancel();
    }

}
