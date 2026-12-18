package org.pianojockl.worldcupbrazil2027;

import org.json.JSONObject;

final class SubstitutionEvent {
    final int team; // 1 = home, 2 = away
    final String minute;
    final String playerOn;
    final String playerOff;

    SubstitutionEvent(int team, String minute, String playerOn, String playerOff) {
        this.team = team;
        this.minute = minute == null ? "" : minute.trim();
        this.playerOn = playerOn == null ? "" : playerOn.trim();
        this.playerOff = playerOff == null ? "" : playerOff.trim();
    }

    static SubstitutionEvent fromJson(JSONObject item) {
        if (item == null) {
            return null;
        }
        String on = item.optString("on", "").trim();
        String off = item.optString("off", "").trim();
        if (on.isEmpty() && off.isEmpty()) {
            return null;
        }
        return new SubstitutionEvent(
                item.optInt("team", 1),
                item.optString("minute", ""),
                on,
                off
        );
    }
}
