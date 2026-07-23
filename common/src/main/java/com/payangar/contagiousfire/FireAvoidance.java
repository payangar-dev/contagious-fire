package com.payangar.contagiousfire;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;

/**
 * The counterpart to {@link FireSpread}: mobs stay away from burning entities so they
 * don't catch fire from contact. Implemented with vanilla's own {@link AvoidEntityGoal}
 * so it behaves like any other flee reaction and stacks cleanly with existing AI.
 */
public final class FireAvoidance {

    /**
     * Goal priority. Low enough to sit under survival goals (float, panic), high enough to
     * win the MOVE control flag over attacking and wandering, so a mob backs off from fire
     * instead of walking into it.
     */
    private static final int PRIORITY = 3;

    /** A burning entity is fled once it comes within this many blocks. */
    private static final float DETECTION_RANGE = 6.0F;
    /** Flee speed multiplier at range... */
    private static final double WALK_SPEED = 1.0;
    /** ...ramping to this once the fire is close (within 7 blocks). */
    private static final double SPRINT_SPEED = 1.3;

    private FireAvoidance() {
    }

    /**
     * Gives a mob the instinct to walk away from any nearby burning entity. Fire-immune
     * mobs are skipped: they can't catch fire, so they have no reason to flee it. Only the
     * potion/type danger matters here, exactly mirroring what {@link FireSpread} spreads.
     */
    public static void install(PathfinderMob mob, GoalSelector goalSelector) {
        if (mob.fireImmune()) {
            return;
        }
        goalSelector.addGoal(PRIORITY, new AvoidEntityGoal<>(
            mob,
            LivingEntity.class,
            LivingEntity::isOnFire,
            DETECTION_RANGE,
            WALK_SPEED,
            SPRINT_SPEED,
            EntitySelector.NO_CREATIVE_OR_SPECTATOR
        ));
    }
}
