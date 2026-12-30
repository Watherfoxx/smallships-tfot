package com.talhanation.smallships.world.entity.ship;

/** Deadlines use game time, which advances even while an entity's chunk is unloaded. */
public final class GhostExpiry {
    private GhostExpiry() {}

    public static long deadline(long now, double seconds, int elapsedTicks) {
        return now + Math.max(0L, (long) Math.ceil(seconds * 20) - Math.max(0, elapsedTicks));
    }

    public static boolean expired(long now, long deadline) {
        return deadline >= 0 && now >= deadline;
    }

    public static boolean shouldDiscard(long now, boolean resumed, boolean sunken, boolean lootDropped,
                                         boolean diving, long idleDeadline, long diveDeadline, long wreckDeadline) {
        if (sunken) return expired(now, wreckDeadline) && (resumed || lootDropped);
        return diving ? expired(now, diveDeadline) : resumed && expired(now, idleDeadline);
    }
}
