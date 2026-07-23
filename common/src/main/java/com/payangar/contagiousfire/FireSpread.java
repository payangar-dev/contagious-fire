package com.payangar.contagiousfire;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.function.Predicate;

/**
 * Contact fire spreading. A burning entity ignites every other entity whose
 * bounding box it currently overlaps.
 *
 * <p>The logic lives here rather than in the mixin so the mixin stays a thin,
 * low-risk hook and the behavior is a plain, readable class.
 */
public final class FireSpread {

    /**
     * How long a freshly ignited entity burns, in seconds. While it keeps touching a
     * burning entity this is refreshed every tick (igniteForSeconds never shortens an
     * existing, longer fire), so the fire only burns out once contact is broken.
     */
    private static final float SPREAD_SECONDS = 5.0F;

    /**
     * Entities that can catch fire from contact: alive, not a spectator, and not immune
     * to fire by entity type (blazes, netherite-heavy mobs, ...). Fire-resistant entities
     * (the potion effect) still catch fire visually but take no damage, exactly like
     * vanilla, so they are intentionally not excluded here.
     */
    private static final Predicate<Entity> CAN_CATCH_FIRE =
        target -> target.isAlive() && !target.isSpectator() && !target.fireImmune();

    private FireSpread() {
    }

    /**
     * Ignites every entity currently overlapping {@code source}'s bounding box.
     * Called once per tick, on the server, only for entities that are actually on fire,
     * so the spatial query runs for the handful of burning entities and nothing else.
     */
    public static void spreadFrom(Entity source, ServerLevel level) {
        List<Entity> touching = level.getEntities(source, source.getBoundingBox(), CAN_CATCH_FIRE);
        for (int i = 0; i < touching.size(); i++) {
            touching.get(i).igniteForSeconds(SPREAD_SECONDS);
        }
    }
}
