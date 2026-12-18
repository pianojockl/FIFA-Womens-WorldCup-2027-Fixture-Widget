package org.pianojockl.worldcupbrazil2027;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

final class Fixture {
    final long id;
    final int number;
    final String matchId;
    final long timestampSeconds;
    final String round;
    final String stage;
    final String stageLabel;
    final String group;
    final String venue;
    final String city;
    final String homeName;
    final String awayName;
    final String homeCode;
    final String awayCode;
    final int homeGoals;
    final int awayGoals;
    final int homePenalties;
    final int awayPenalties;
    final String statusShort;
    final String statusLong;
    final int elapsed;
    final List<GoalEvent> homeScorers;
    final List<GoalEvent> awayScorers;

    Fixture(
            long id,
            int number,
            String matchId,
            long timestampSeconds,
            String round,
            String stage,
            String stageLabel,
            String group,
            String venue,
            String city,
            String homeName,
            String awayName,
            String homeCode,
            String awayCode,
            int homeGoals,
            int awayGoals,
            int homePenalties,
            int awayPenalties,
            String statusShort,
            String statusLong,
            int elapsed,
            List<GoalEvent> homeScorers,
            List<GoalEvent> awayScorers
    ) {
        this.id = id;
        this.number = number;
        this.matchId = clean(matchId);
        this.timestampSeconds = timestampSeconds;
        this.round = clean(round);
        this.stage = clean(stage);
        this.stageLabel = clean(stageLabel);
        this.group = clean(group);
        this.venue = clean(venue);
        this.city = clean(city);
        this.homeName = clean(homeName).isEmpty() ? "TBD" : clean(homeName);
        this.awayName = clean(awayName).isEmpty() ? "TBD" : clean(awayName);
        this.homeCode = clean(homeCode);
        this.awayCode = clean(awayCode);
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.homePenalties = homePenalties;
        this.awayPenalties = awayPenalties;
        this.statusShort = clean(statusShort);
        this.statusLong = clean(statusLong);
        this.elapsed = elapsed;
        this.homeScorers = homeScorers != null ? homeScorers : new ArrayList<GoalEvent>();
        this.awayScorers = awayScorers != null ? awayScorers : new ArrayList<GoalEvent>();
    }

    static Fixture fromJson(JSONObject item) {
        int number = item.optInt("num", 0);
        String matchId = item.optString("id", "");
        long id = number > 0 ? number : stableId(item);

        int homeGoals = -1;
        int awayGoals = -1;
        int homePenalties = -1;
        int awayPenalties = -1;
        JSONObject score = item.optJSONObject("score");
        if (score != null) {
            JSONArray fullTime = score.optJSONArray("ft");
            if (fullTime != null && fullTime.length() >= 2) {
                homeGoals = fullTime.optInt(0, -1);
                awayGoals = fullTime.optInt(1, -1);
            }
            JSONArray penalties = score.optJSONArray("pen");
            if (penalties != null && penalties.length() >= 2) {
                homePenalties = penalties.optInt(0, -1);
                awayPenalties = penalties.optInt(1, -1);
            }
        }

        String status = clean(item.optString("status", ""));
        if (status.isEmpty()) {
            status = homeGoals >= 0 && awayGoals >= 0 ? "FT" : "NS";
        }
        String statusLong;
        if ("FT".equals(status)) {
            statusLong = "Match Finished";
        } else if ("LIVE".equals(status)) {
            statusLong = "Live";
        } else {
            statusLong = "Not Started";
        }

        long timestamp = parseUtc(item.optString("utc"));
        if (timestamp <= 0) {
            timestamp = parseTimestamp(item.optString("date"), item.optString("time"));
        }

        return new Fixture(
                id,
                number,
                matchId,
                timestamp,
                item.optString("round"),
                item.optString("stage"),
                item.optString("stageLabel"),
                item.optString("group"),
                item.optString("ground"),
                item.optString("city"),
                item.optString("team1"),
                item.optString("team2"),
                item.optString("team1Code"),
                item.optString("team2Code"),
                homeGoals,
                awayGoals,
                homePenalties,
                awayPenalties,
                status,
                statusLong,
                item.optInt("elapsed", 0),
                parseGoals(item.optJSONArray("goals1")),
                parseGoals(item.optJSONArray("goals2"))
        );
    }

    boolean hasScore() {
        return homeGoals >= 0 && awayGoals >= 0;
    }

    boolean hasPenalties() {
        return homePenalties >= 0 && awayPenalties >= 0;
    }

    String matchTitle() {
        return homeName + " vs " + awayName;
    }

    String scoreTitle() {
        if (hasScore()) {
            return homeName + " " + homeGoals + " - " + awayGoals + " " + awayName;
        }
        return matchTitle();
    }

    String scoreText() {
        if (!hasScore()) {
            return "vs";
        }
        String text = homeGoals + "\u2013" + awayGoals;
        if (hasPenalties()) {
            text += " (" + homePenalties + "\u2013" + awayPenalties + " p)";
        }
        return text;
    }

    String dateLine() {
        if (timestampSeconds <= 0) {
            return "Time TBD";
        }
        Date date = new Date(timestampSeconds * 1000L);
        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault());
        return format.format(date);
    }

    String dateLineShort() {
        if (timestampSeconds <= 0) {
            return "Time TBD";
        }
        SimpleDateFormat format = new SimpleDateFormat("d MMM \u00b7 HH:mm", Locale.getDefault());
        return format.format(new Date(timestampSeconds * 1000L));
    }

    String locationLine() {
        if (venue.isEmpty() && city.isEmpty()) {
            return round;
        }
        if (venue.isEmpty()) {
            return city;
        }
        if (city.isEmpty()) {
            return venue;
        }
        return venue + " \u00b7 " + city;
    }

    String statusLine() {
        if (isLive()) {
            String clock = elapsed > 0 ? " \u00b7 " + elapsed + "'" : "";
            return "Live" + clock;
        }
        if (isFinished()) {
            return dateLineShort() + " \u00b7 Full time";
        }
        return dateLine();
    }

    String shortRound() {
        if (!stageLabel.isEmpty()) {
            return stageLabel;
        }
        return round;
    }

    String homeLabel() {
        return withFlag(homeCode, homeName);
    }

    String awayLabel() {
        return withFlag(awayCode, awayName);
    }

    private static String withFlag(String code, String name) {
        String flag = FlagEmoji.forCode(code);
        return flag.isEmpty() ? name : flag + "  " + name;
    }

    String shareText() {
        StringBuilder sb = new StringBuilder();
        sb.append(scoreTitle()).append('\n');
        if (!dateLine().equals("Time TBD")) {
            sb.append(dateLine()).append('\n');
        }
        String place = locationLine();
        if (!place.isEmpty()) {
            sb.append(place).append('\n');
        }
        if (!round.isEmpty()) {
            sb.append(round);
        }
        return sb.toString().trim();
    }

    boolean isLive() {
        return "LIVE".equals(statusShort);
    }

    boolean isFinished() {
        return "FT".equals(statusShort);
    }

    boolean isUpcoming() {
        return !isLive() && !isFinished();
    }

    private static List<GoalEvent> parseGoals(JSONArray array) {
        List<GoalEvent> list = new ArrayList<>();
        if (array == null) {
            return list;
        }
        for (int i = 0; i < array.length(); i++) {
            try {
                JSONObject goal = array.getJSONObject(i);
                list.add(new GoalEvent(
                        goal.optString("name"),
                        goal.optString("minute"),
                        goal.optBoolean("owngoal", false),
                        goal.optBoolean("penalty", false)
                ));
            } catch (Exception ignored) {
            }
        }
        return list;
    }

    private static String clean(String value) {
        if (value == null || "null".equalsIgnoreCase(value)) {
            return "";
        }
        return value.trim();
    }

    private static long parseTimestamp(String date, String time) {
        try {
            String[] parts = clean(time).split(" ");
            String clock = parts.length > 0 ? parts[0] : "00:00";
            String zone = parts.length > 1 ? parts[1] : "UTC";
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            format.setLenient(false);
            format.setTimeZone(TimeZone.getTimeZone(toGmtZone(zone)));
            Date parsed = format.parse(clean(date) + " " + clock);
            return parsed == null ? 0 : parsed.getTime() / 1000L;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static long parseUtc(String iso) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date parsed = format.parse(clean(iso));
            return parsed == null ? 0 : parsed.getTime() / 1000L;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static String toGmtZone(String zone) {
        String cleanZone = clean(zone).replace("UTC", "GMT");
        if ("GMT".equals(cleanZone)) {
            return cleanZone;
        }
        int signIndex = Math.max(cleanZone.indexOf('+'), cleanZone.indexOf('-'));
        if (signIndex < 0) {
            return "GMT";
        }
        String offset = cleanZone.substring(signIndex);
        if (!offset.contains(":")) {
            offset = offset + ":00";
        }
        return "GMT" + offset;
    }

    private static long stableId(JSONObject item) {
        String seed = item.optString("date")
                + item.optString("time")
                + item.optString("team1")
                + item.optString("team2")
                + item.optString("round");
        return Math.abs(seed.hashCode());
    }
}
