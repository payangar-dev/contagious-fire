package com.payangar.contagiousfire.mixin;

import com.payangar.contagiousfire.FireSpread;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Spreads fire between entities that touch. Purely additive TAIL hook, no vanilla
 * behavior is replaced, so it stacks cleanly with other mods.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void contagiousfire$spreadFireOnContact(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        // Cheapest possible gate first: a single int read that skips every entity which
        // is not currently burning, i.e. nearly all of them, on every tick.
        if (self.getRemainingFireTicks() <= 0) {
            return;
        }
        // Fire only spreads on the authoritative server side.
        if (!(self.level() instanceof ServerLevel level)) {
            return;
        }
        // isOnFire() also excludes a fire-immune source (which is never truly "on fire").
        // Runs only for the rare burning entities, so its cost does not matter.
        if (!self.isOnFire()) {
            return;
        }
        FireSpread.spreadFrom(self, level);
    }
}
