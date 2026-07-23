package com.payangar.contagiousfire.mixin;

import com.payangar.contagiousfire.FireAvoidance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a fire-avoidance goal to every mob so it keeps its distance from burning
 * entities. Additive TAIL hook on the constructor, no vanilla behavior is replaced.
 */
@Mixin(Mob.class)
public abstract class MobMixin {

    @Shadow @Final protected GoalSelector goalSelector;

    // TAIL of the Mob constructor: the navigation exists and, on a server, vanilla goals
    // have already been registered. Vanilla only registers goals for ServerLevel mobs
    // (AI never runs client-side), so the avoidance goal is added under the same guard.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void contagiousfire$addFireAvoidance(EntityType<?> type, Level level, CallbackInfo ci) {
        if (level instanceof ServerLevel && (Object) this instanceof PathfinderMob mob) {
            FireAvoidance.install(mob, this.goalSelector);
        }
    }
}
