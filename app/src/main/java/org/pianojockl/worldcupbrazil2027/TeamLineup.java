package org.pianojockl.worldcupbrazil2027;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

final class TeamLineup {
    final String formation;
    final List<LineupPlayer> starters;
    final List<LineupPlayer> substitutes;

    TeamLineup(String formation, List<LineupPlayer> starters, List<LineupPlayer> substitutes) {
        this.formation = formation == null ? "" : formation.trim();
        this.starters = starters != null ? starters : new ArrayList<LineupPlayer>();
        this.substitutes = substitutes != null ? substitutes : new ArrayList<LineupPlayer>();
    }

    static TeamLineup fromJson(JSONObject item) {
        if (item == null) {
            return null;
        }
        String formation = item.optString("formation", "").trim();
        List<LineupPlayer> starters = parsePlayers(item.optJSONArray("starters"));
        List<LineupPlayer> substitutes = parsePlayers(item.optJSONArray("substitutes"));
        if (formation.isEmpty() && starters.isEmpty() && substitutes.isEmpty()) {
            return null;
        }
        return new TeamLineup(formation, starters, substitutes);
    }

    private static List<LineupPlayer> parsePlayers(JSONArray array) {
        List<LineupPlayer> players = new ArrayList<>();
        if (array == null) {
            return players;
        }
        for (int i = 0; i < array.length(); i++) {
            LineupPlayer player = LineupPlayer.fromJson(array.optJSONObject(i));
            if (player != null) {
                players.add(player);
            }
        }
        return players;
    }

    boolean hasPlayers() {
        return !starters.isEmpty() || !substitutes.isEmpty();
    }
}
