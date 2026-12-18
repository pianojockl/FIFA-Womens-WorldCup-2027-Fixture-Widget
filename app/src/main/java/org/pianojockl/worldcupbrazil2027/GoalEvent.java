package org.pianojockl.worldcupbrazil2027;

import android.content.Context;

/**
 * A single goal event, parsed from the generated FIFA match data.
 */
final class GoalEvent {
    final String name;
    final String minute;
    final boolean isOwnGoal;
    final boolean isPenalty;

    GoalEvent(String name, String minute, boolean isOwnGoal, boolean isPenalty) {
        this.name = name == null ? "" : name.trim();
        this.minute = minute == null ? "" : minute.trim();
        this.isOwnGoal = isOwnGoal;
        this.isPenalty = isPenalty;
    }

    /**
     * Human-readable label, e.g. "67'  Raúl Jiménez (P)".
     */
    String label(Context context) {
        StringBuilder sb = new StringBuilder();
        if (!minute.isEmpty()) {
            sb.append(minute);
            if (!minute.endsWith("'")) {
                sb.append("'");
            }
            sb.append("  ");
        }
        sb.append(name);
        if (isPenalty) {
            sb.append(context.getString(R.string.goal_penalty_marker));
        }
        if (isOwnGoal) {
            sb.append(context.getString(R.string.goal_own_goal_marker));
        }
        return sb.toString();
    }
}
