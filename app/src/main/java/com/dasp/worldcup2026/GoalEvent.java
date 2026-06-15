package com.dasp.worldcup2026;

/**
 * Represents a single goal event within a match.
 * Parsed from the openfootball "goals1" / "goals2" JSON arrays.
 */
final class GoalEvent {
    final String name;
    final String minute;
    final boolean isOwnGoal;
    final boolean isPenalty;

    GoalEvent(String name, String minute, boolean isOwnGoal, boolean isPenalty) {
        this.name    = name   == null ? "" : name.trim();
        this.minute  = minute == null ? "" : minute.trim();
        this.isOwnGoal  = isOwnGoal;
        this.isPenalty  = isPenalty;
    }

    /**
     * Human-readable label, e.g. "67'  Raúl Jiménez (P)"
     */
    String label() {
        StringBuilder sb = new StringBuilder();
        if (!minute.isEmpty()) sb.append(minute).append("'  ");
        sb.append(name);
        if (isPenalty) sb.append(" (P)");
        if (isOwnGoal) sb.append(" (OG)");
        return sb.toString();
    }
}
