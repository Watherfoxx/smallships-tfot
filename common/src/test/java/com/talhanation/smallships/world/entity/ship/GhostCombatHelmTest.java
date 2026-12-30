package com.talhanation.smallships.world.entity.ship;

import java.util.EnumSet;
import java.util.Random;

public final class GhostCombatHelmTest {
    public static void main(String[] args) {
        long idleDeadline = GhostExpiry.deadline(1000, 20, 0);
        check(!GhostExpiry.shouldDiscard(1399, true, false, false, false, idleDeadline, -1, -1),
                "resume before expiration keeps the ship");
        check(GhostExpiry.shouldDiscard(2000, true, false, false, false, idleDeadline, -1, -1),
                "unloaded ship expires before combat can refresh it");
        check(!GhostExpiry.shouldDiscard(1400, false, false, false, false, idleDeadline, -1, -1),
                "continuously loaded idle ship gets its dive animation");
        check(GhostExpiry.shouldDiscard(2000, true, false, false, true, idleDeadline, 1460, -1),
                "unloaded dive expires");
        check(GhostExpiry.shouldDiscard(2000, true, true, false, false, -1, -1, 1600),
                "expired reloaded wreck is removed even if loot was never dropped");
        check(!GhostExpiry.shouldDiscard(1000, false, true, false, false, -1, -1, 1000),
                "zero-delay live sinking can drop rewards once");
        check(GhostExpiry.shouldDiscard(1001, false, true, true, false, -1, -1, 1000),
                "zero-delay wreck expires after rewards");
        check(GhostExpiry.deadline(1000, 30, 200) == 1400, "legacy wreck preserves remaining duration");
        check(GhostExpiry.deadline(1000, 30, 900) == 1000, "already overdue legacy wreck");
        check(!GhostExpiry.expired(2000, -1), "missing deadline needs migration");
        Random random = new Random(7);
        var helm = new GhostCombatHelm();
        helm.tick(input(0, 0, 0, 5, 0, false), random::nextInt);
        check(helm.maneuver() == GhostCombatHelm.Maneuver.DISENGAGE, "escape close targets");
        helm = new GhostCombatHelm();
        for (int i = 0; i < 80; i++) helm.tick(input(0, 0, 0, 30, 0, true), random::nextInt);
        check(helm.maneuver() == GhostCombatHelm.Maneuver.RECOVER, "stuck recovery");
        helm = new GhostCombatHelm();
        helm.tick(input(0, 0, 0, 30, 0, true), random::nextInt);
        helm.tick(input(0.1, 0, 0, 30, 20, true), random::nextInt);
        check(helm.maneuver() == GhostCombatHelm.Maneuver.WEAVE, "react to a heavy hit");
        helm = new GhostCombatHelm();
        var modes = EnumSet.noneOf(GhostCombatHelm.Maneuver.class);
        for (int i = 0; i < 4000; i++) {
            // Moving ship, persistent bad angle: must try different tactics.
            var order = helm.tick(input(i * 0.1, 0, 0, 30, 0, false), random::nextInt);
            modes.add(helm.maneuver());
            check(Float.isFinite(order.yaw()) && Math.abs(order.yaw()) <= 180, "bounded heading");
            check(order.speed() >= 0 && order.speed() <= 0.25, "bounded speed");
        }
        check(modes.size() >= 5, "varied failed-angle maneuvers");
        var far = new GhostCombatHelm().tick(input(0, 0, 0, 100, 0, false), random::nextInt);
        check(!far.fire(), "no firing beyond range");
        var coincident = new GhostCombatHelm().tick(input(0, 0, 0, 0, 0, false), random::nextInt);
        check(Float.isFinite(coincident.yaw()), "overlapping positions");
        System.out.println("Ghost combat helm regression tests passed");
    }

    private static GhostCombatHelm.Input input(double x, double z, float yaw, double distance,
                                               double damage, boolean angle) {
        return new GhostCombatHelm.Input(x, z, yaw, x + distance, z, 0.15, 0, damage, 250, angle);
    }
    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
