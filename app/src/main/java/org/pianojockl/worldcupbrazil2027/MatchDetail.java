package org.pianojockl.worldcupbrazil2027;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

final class MatchDetail {
    final TeamLineup homeLineup;
    final TeamLineup awayLineup;
    final List<CardEvent> cards;
    final List<SubstitutionEvent> substitutions;
    final float possessionHome;
    final float possessionAway;
    final int attendance;
    final String weatherDescription;
    final String temperature;
    final String humidity;
    final String windSpeed;
    final String referee;

    MatchDetail(
            TeamLineup homeLineup,
            TeamLineup awayLineup,
            List<CardEvent> cards,
            List<SubstitutionEvent> substitutions,
            float possessionHome,
            float possessionAway,
            int attendance,
            String weatherDescription,
            String temperature,
            String humidity,
            String windSpeed,
            String referee
    ) {
        this.homeLineup = homeLineup;
        this.awayLineup = awayLineup;
        this.cards = cards != null ? cards : new ArrayList<CardEvent>();
        this.substitutions = substitutions != null ? substitutions : new ArrayList<SubstitutionEvent>();
        this.possessionHome = possessionHome;
        this.possessionAway = possessionAway;
        this.attendance = attendance;
        this.weatherDescription = clean(weatherDescription);
        this.temperature = clean(temperature);
        this.humidity = clean(humidity);
        this.windSpeed = clean(windSpeed);
        this.referee = clean(referee);
    }

    static MatchDetail fromJson(JSONObject item) {
        if (item == null) {
            return null;
        }
        TeamLineup homeLineup = TeamLineup.fromJson(item.optJSONObject("homeLineup"));
        TeamLineup awayLineup = TeamLineup.fromJson(item.optJSONObject("awayLineup"));
        List<CardEvent> cards = new ArrayList<>();
        JSONArray cardsArray = item.optJSONArray("cards");
        if (cardsArray != null) {
            for (int i = 0; i < cardsArray.length(); i++) {
                CardEvent card = CardEvent.fromJson(cardsArray.optJSONObject(i));
                if (card != null) {
                    cards.add(card);
                }
            }
        }
        List<SubstitutionEvent> substitutions = new ArrayList<>();
        JSONArray subsArray = item.optJSONArray("substitutions");
        if (subsArray != null) {
            for (int i = 0; i < subsArray.length(); i++) {
                SubstitutionEvent sub = SubstitutionEvent.fromJson(subsArray.optJSONObject(i));
                if (sub != null) {
                    substitutions.add(sub);
                }
            }
        }

        float possessionHome = -1f;
        float possessionAway = -1f;
        int attendance = -1;
        String weatherDescription = "";
        String temperature = "";
        String humidity = "";
        String windSpeed = "";
        String referee = "";

        JSONObject stats = item.optJSONObject("stats");
        if (stats != null) {
            JSONArray possession = stats.optJSONArray("possession");
            if (possession != null && possession.length() >= 2) {
                double home = possession.optDouble(0, -1.0);
                double away = possession.optDouble(1, -1.0);
                if (home >= 0 && away >= 0) {
                    possessionHome = (float) home;
                    possessionAway = (float) away;
                }
            }
            attendance = stats.optInt("attendance", -1);
            JSONObject weather = stats.optJSONObject("weather");
            if (weather != null) {
                weatherDescription = weather.optString("description", "");
                temperature = weather.optString("temperature", "");
                humidity = weather.optString("humidity", "");
                windSpeed = weather.optString("windSpeed", "");
            }
            referee = stats.optString("referee", "");
        }

        return new MatchDetail(
                homeLineup,
                awayLineup,
                cards,
                substitutions,
                possessionHome,
                possessionAway,
                attendance,
                weatherDescription,
                temperature,
                humidity,
                windSpeed,
                referee
        );
    }

    boolean hasLineups() {
        return (homeLineup != null && homeLineup.hasPlayers())
                || (awayLineup != null && awayLineup.hasPlayers());
    }

    boolean hasStats() {
        return possessionHome >= 0f || attendance >= 0 || !weatherDescription.isEmpty()
                || !temperature.isEmpty() || !humidity.isEmpty() || !windSpeed.isEmpty()
                || !referee.isEmpty();
    }

    private static String clean(String value) {
        if (value == null || "null".equalsIgnoreCase(value)) {
            return "";
        }
        return value.trim();
    }
}
