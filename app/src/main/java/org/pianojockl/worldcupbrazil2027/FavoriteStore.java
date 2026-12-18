package org.pianojockl.worldcupbrazil2027;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Stores the teams the user follows. Real teams are keyed by FIFA code, while
 * placeholder teams fall back to their display name.
 */
final class FavoriteStore {
    private static final String PREFS = "worldcup_favorites";
    private static final String KEY_TEAMS = "team_keys";

    private FavoriteStore() {
    }

    static Set<String> get(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> stored = prefs.getStringSet(KEY_TEAMS, Collections.<String>emptySet());
        return stored == null ? new HashSet<String>() : new HashSet<>(stored);
    }

    static void save(Context context, Set<String> favorites) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY_TEAMS, new HashSet<>(favorites))
                .apply();
    }

    static String key(String code, String name) {
        if (code != null && !code.trim().isEmpty()) {
            return code.trim();
        }
        return "name:" + (name == null ? "" : name.trim());
    }

    static boolean isTeamFavorite(Set<String> favorites, String code, String name) {
        return favorites.contains(key(code, name));
    }

    static boolean matchesFixture(Set<String> favorites, Fixture fixture) {
        return isTeamFavorite(favorites, fixture.homeCode, fixture.homeName)
                || isTeamFavorite(favorites, fixture.awayCode, fixture.awayName);
    }
}
