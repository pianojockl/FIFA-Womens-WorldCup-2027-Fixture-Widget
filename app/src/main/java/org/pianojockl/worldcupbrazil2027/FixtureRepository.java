package org.pianojockl.worldcupbrazil2027;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

final class FixtureRepository {
    /**
     * Outside the tournament the schedule changes rarely, so a daily refresh is
     * plenty. During the tournament window (23 June - 26 July 2027) refresh
     * more often so scores and goal scorers show up.
     */
    static final long DAILY_UPDATE_INTERVAL_MS = 24L * 60L * 60L * 1000L;
    static final long TOURNAMENT_UPDATE_INTERVAL_MS = 30L * 60L * 1000L;

    private static final String DATA_URL =
            "https://raw.githubusercontent.com/pianojockl/FIFA-Womens-WorldCup-2027-Fixture-Widget"
                    + "/main/app/src/main/assets/worldcup_2027.json";
    private static final String ASSET_NAME = "worldcup_2027.json";
    private static final String PREFS = "worldcup_data";
    private static final String KEY_JSON = "json";
    private static final String KEY_UPDATED_AT = "updated_at";
    private static final String KEY_LAST_ERROR = "last_error";
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 15000;

    private final Context context;

    FixtureRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    static long updateIntervalMs() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear();
        calendar.set(2027, Calendar.JUNE, 23, 0, 0, 0);
        long windowStart = calendar.getTimeInMillis();
        calendar.clear();
        calendar.set(2027, Calendar.JULY, 26, 6, 0, 0);
        long windowEnd = calendar.getTimeInMillis();
        long now = System.currentTimeMillis();
        if (now >= windowStart && now <= windowEnd) {
            return TOURNAMENT_UPDATE_INTERVAL_MS;
        }
        return DAILY_UPDATE_INTERVAL_MS;
    }

    List<Fixture> cachedFixtures() {
        return parseFixtures(loadBestJson());
    }

    List<Team> cachedTeams() {
        List<Team> teams = parseTeams(loadBestJson());
        if (!teams.isEmpty()) {
            return teams;
        }
        // Fall back to deriving the team list from group fixtures.
        Map<String, Team> byCode = new LinkedHashMap<>();
        for (Fixture fixture : cachedFixtures()) {
            if (!"group".equals(fixture.stage)) {
                continue;
            }
            addTeam(byCode, fixture.homeCode, fixture.homeName, fixture.group);
            addTeam(byCode, fixture.awayCode, fixture.awayName, fixture.group);
        }
        teams = new ArrayList<>(byCode.values());
        Collections.sort(teams, new Comparator<Team>() {
            @Override
            public int compare(Team left, Team right) {
                int group = left.group.compareTo(right.group);
                return group != 0 ? group : left.name.compareToIgnoreCase(right.name);
            }
        });
        return teams;
    }

    List<Fixture> refreshIfStale() throws Exception {
        if (!isStale()) {
            return cachedFixtures();
        }
        return refreshNow();
    }

    List<Fixture> refreshNow() throws Exception {
        String json = fetchOnlineJson();
        List<Fixture> fixtures = parseFixtures(json);
        if (fixtures.isEmpty()) {
            throw new IllegalStateException("Downloaded schedule is empty");
        }
        prefs().edit()
                .putString(KEY_JSON, json)
                .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                .putString(KEY_LAST_ERROR, "")
                .apply();
        WidgetRefresh.updateAll(context);
        return fixtures;
    }

    boolean isStale() {
        long updatedAt = prefs().getLong(KEY_UPDATED_AT, 0L);
        return updatedAt == 0L || System.currentTimeMillis() - updatedAt >= updateIntervalMs();
    }

    String dataSourceLine() {
        long updatedAt = prefs().getLong(KEY_UPDATED_AT, 0L);
        String error = prefs().getString(KEY_LAST_ERROR, "");
        if (!error.isEmpty()) {
            return context.getString(R.string.status_last_error);
        }
        if (updatedAt == 0L) {
            return context.getString(R.string.status_bundled);
        }
        DateFormat format = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT,
                Locale.getDefault()
        );
        return context.getString(R.string.status_updated, format.format(new Date(updatedAt)));
    }

    String lastError() {
        return prefs().getString(KEY_LAST_ERROR, "");
    }

    void saveError(String message) {
        prefs().edit().putString(KEY_LAST_ERROR, message == null ? "" : message).apply();
    }

    private List<Fixture> parseFixtures(String rawJson) {
        List<Fixture> fixtures = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray array = root.optJSONArray("matches");
            if (array == null) {
                return fixtures;
            }
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item != null) {
                    fixtures.add(Fixture.fromJson(item));
                }
            }
            Collections.sort(fixtures, new Comparator<Fixture>() {
                @Override
                public int compare(Fixture left, Fixture right) {
                    int matchNumber = Integer.compare(left.number, right.number);
                    if (left.number > 0 && right.number > 0 && matchNumber != 0) {
                        return matchNumber;
                    }
                    return Long.compare(left.timestampSeconds, right.timestampSeconds);
                }
            });
        } catch (Exception ignored) {
            return new ArrayList<>();
        }
        return fixtures;
    }

    private List<Team> parseTeams(String rawJson) {
        List<Team> teams = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray array = root.optJSONArray("teams");
            if (array == null) {
                return teams;
            }
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String code = item.optString("code", "").trim();
                String name = item.optString("name", "").trim();
                if (code.isEmpty() || name.isEmpty()) {
                    continue;
                }
                teams.add(new Team(name, code, item.optString("group", "")));
            }
        } catch (Exception ignored) {
            return new ArrayList<>();
        }
        return teams;
    }

    private static void addTeam(Map<String, Team> byCode, String code, String name, String group) {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            return;
        }
        String key = code.trim();
        if (!byCode.containsKey(key)) {
            byCode.put(key, new Team(name.trim(), key, group == null ? "" : group.trim()));
        }
    }

    private String loadBestJson() {
        String cached = prefs().getString(KEY_JSON, "");
        if (!cached.isEmpty() && !parseFixtures(cached).isEmpty()) {
            return cached;
        }
        try {
            return readAsset();
        } catch (Exception ignored) {
            return "{\"matches\":[]}";
        }
    }

    private String fetchOnlineJson() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(DATA_URL).openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");
        int code = connection.getResponseCode();
        InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
        String body = stream == null ? "" : readStream(stream);
        connection.disconnect();
        if (code < 200 || code >= 300) {
            throw new IllegalStateException("Schedule download failed: HTTP " + code);
        }
        return body;
    }

    private String readAsset() throws Exception {
        InputStream stream = context.getAssets().open(ASSET_NAME);
        return readStream(stream);
    }

    private static String readStream(InputStream stream) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            builder.append(line);
        }
        reader.close();
        return builder.toString();
    }

    private SharedPreferences prefs() {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
