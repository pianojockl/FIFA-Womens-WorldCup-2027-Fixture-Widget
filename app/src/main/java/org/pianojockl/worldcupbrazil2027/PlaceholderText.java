package org.pianojockl.worldcupbrazil2027;

import android.content.Context;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns raw FIFA placeholder keys such as "1A", "W49", "RU61" and
 * "A4 - PO 1 (AUT/SLV)" into localized descriptions.
 */
final class PlaceholderText {
    private static final Pattern GROUP_POSITION = Pattern.compile("^([12])([A-H])$");
    private static final Pattern MATCH_WINNER = Pattern.compile("^W(\\d+)$");
    private static final Pattern MATCH_LOSER = Pattern.compile("^RU(\\d+)$");
    private static final Pattern PLAYOFF = Pattern.compile(
            "^[A-H][1-4] - PO (\\d+) \\(([A-Z]{3})/([A-Z]{3})\\)$");

    private PlaceholderText() {
    }

    static String format(Context context, String rawKey, String fallback) {
        String key = rawKey == null ? "" : rawKey.trim();
        if (!key.isEmpty()) {
            String localized = formatKey(context, key);
            if (localized != null) {
                return localized;
            }
        }
        if (fallback != null && !fallback.trim().isEmpty()) {
            return fallback.trim();
        }
        if (!key.isEmpty()) {
            return key;
        }
        return context.getString(R.string.team_tbd);
    }

    private static String formatKey(Context context, String key) {
        Matcher group = GROUP_POSITION.matcher(key);
        if (group.matches()) {
            String letter = group.group(2);
            int template = "1".equals(group.group(1))
                    ? R.string.placeholder_winner_group
                    : R.string.placeholder_runner_up_group;
            return context.getString(template, letter);
        }
        Matcher winner = MATCH_WINNER.matcher(key);
        if (winner.matches()) {
            try {
                return context.getString(R.string.placeholder_winner_match, Integer.parseInt(winner.group(1)));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        Matcher loser = MATCH_LOSER.matcher(key);
        if (loser.matches()) {
            try {
                return context.getString(R.string.placeholder_loser_match, Integer.parseInt(loser.group(1)));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        Matcher playoff = PLAYOFF.matcher(key);
        if (playoff.matches()) {
            try {
                return context.getString(R.string.placeholder_playoff_winner, Integer.parseInt(playoff.group(1)));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
