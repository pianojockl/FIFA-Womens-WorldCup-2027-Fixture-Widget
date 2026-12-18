package org.pianojockl.worldcupbrazil2027;

import org.json.JSONObject;

final class CardEvent {
    final int team; // 1 = home, 2 = away
    final String minute;
    final String name;
    final int card; // 1 = yellow, otherwise red

    CardEvent(int team, String minute, String name, int card) {
        this.team = team;
        this.minute = minute == null ? "" : minute.trim();
        this.name = name == null ? "" : name.trim();
        this.card = card;
    }

    static CardEvent fromJson(JSONObject item) {
        if (item == null) {
            return null;
        }
        String name = item.optString("name", "").trim();
        if (name.isEmpty()) {
            return null;
        }
        return new CardEvent(
                item.optInt("team", 1),
                item.optString("minute", ""),
                name,
                item.optInt("card", 1)
        );
    }

    boolean isYellow() {
        return card == 1;
    }
}
