package org.pianojockl.worldcupbrazil2027;

import org.json.JSONObject;

final class LineupPlayer {
    final String name;
    final int number;

    LineupPlayer(String name, int number) {
        this.name = name == null ? "" : name.trim();
        this.number = number;
    }

    static LineupPlayer fromJson(JSONObject item) {
        if (item == null) {
            return null;
        }
        String name = item.optString("name", "").trim();
        if (name.isEmpty()) {
            return null;
        }
        int number = item.optInt("number", -1);
        return new LineupPlayer(name, number);
    }

    String label() {
        if (number > 0) {
            return number + "  " + name;
        }
        return name;
    }
}
