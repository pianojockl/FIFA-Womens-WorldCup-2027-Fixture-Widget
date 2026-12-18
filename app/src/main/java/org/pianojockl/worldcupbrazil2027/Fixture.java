package org.pianojockl.worldcupbrazil2027;

import android.content.Context;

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
    final int matchday;
    final String venue;
    final String city;
    final String homeName;
    final String awayName;
    final String homeCode;
    final String awayCode;
    final String homeKey;
    final String awayKey;
    final int homeGoals;
    final int awayGoals;
    final int homePenalties;
    final int awayPenalties;
    final String statusShort;
    final int elapsed;
    final List<GoalEvent> homeScorers;
    final List<GoalEvent> awayScorers;
    final MatchDetail detail;

    Fixture(
            long id,
            int number,
            String matchId,
            long timestampSeconds,
            String round,
            String stage,
            String stageLabel,
            String group,
            int matchday,
            String venue,
            String city,
            String homeName,
            String awayName,
            String homeCode,
            String awayCode,
            String homeKey,
            String awayKey,
            int homeGoals,
            int awayGoals,
            int homePenalties,
            int awayPenalties,
            String statusShort,
            int elapsed,
            List<GoalEvent> homeScorers,
            List<GoalEvent> awayScorers,
            MatchDetail detail
    ) {
        this.id = id;
        this.number = number;
        this.matchId = clean(matchId);
        this.timestampSeconds = timestampSeconds;
        this.round = clean(round);
        this.stage = clean(stage);
        this.stageLabel = clean(stageLabel);
        this.group = clean(group);
        this.matchday = matchday;
        this.venue = clean(venue);
        this.city = clean(city);
        this.homeName = clean(homeName).isEmpty() ? "TBD" : clean(homeName);
        this.awayName = clean(awayName).isEmpty() ? "TBD" : clean(awayName);
        this.homeCode = clean(homeCode);
        this.awayCode = clean(awayCode);
        this.homeKey = clean(homeKey);
        this.awayKey = clean(awayKey);
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.homePenalties = homePenalties;
        this.awayPenalties = awayPenalties;
        this.statusShort = clean(statusShort);
        this.elapsed = elapsed;
        this.homeScorers = homeScorers != null ? homeScorers : new ArrayList<GoalEvent>();
        this.awayScorers = awayScorers != null ? awayScorers : new ArrayList<GoalEvent>();
        this.detail = detail;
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
                item.optInt("matchday", 0),
                item.optString("ground"),
                item.optString("city"),
                item.optString("team1"),
                item.optString("team2"),
                item.optString("team1Code"),
                item.optString("team2Code"),
                item.optString("team1Key"),
                item.optString("team2Key"),
                homeGoals,
                awayGoals,
                homePenalties,
                awayPenalties,
                status,
                item.optInt("elapsed", 0),
                parseGoals(item.optJSONArray("goals1")),
                parseGoals(item.optJSONArray("goals2")),
                MatchDetail.fromJson(item.optJSONObject("detail"))
        );
    }

    boolean hasScore() {
        return homeGoals >= 0 && awayGoals >= 0;
    }

    boolean hasPenalties() {
        return homePenalties >= 0 && awayPenalties >= 0;
    }

    String homeDisplayName(Context context) {
        return TeamNames.display(context, homeCode, homeName, homeKey);
    }

    String awayDisplayName(Context context) {
        return TeamNames.display(context, awayCode, awayName, awayKey);
    }

    String matchTitle(Context context) {
        return context.getString(R.string.match_title_format,
                homeDisplayName(context), awayDisplayName(context));
    }

    String scoreTitle(Context context) {
        if (hasScore()) {
            return homeDisplayName(context) + " " + homeGoals + " - " + awayGoals + " "
                    + awayDisplayName(context);
        }
        return matchTitle(context);
    }

    String scoreText(Context context) {
        if (!hasScore()) {
            return context.getString(R.string.score_vs);
        }
        String text = homeGoals + "\u2013" + awayGoals;
        if (hasPenalties()) {
            text += context.getString(R.string.score_penalties_format, homePenalties, awayPenalties);
        }
        return text;
    }

    String dateLine(Context context) {
        if (timestampSeconds <= 0) {
            return context.getString(R.string.time_tbd);
        }
        Date date = new Date(timestampSeconds * 1000L);
        DateFormat format = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT, appLocale(context));
        return format.format(date);
    }

    String dateLineShort(Context context) {
        if (timestampSeconds <= 0) {
            return context.getString(R.string.time_tbd);
        }
        SimpleDateFormat format = new SimpleDateFormat("d MMM \u00b7 HH:mm", appLocale(context));
        return format.format(new Date(timestampSeconds * 1000L));
    }

    String locationLine(Context context) {
        if (venue.isEmpty() && city.isEmpty()) {
            return roundLabel(context);
        }
        if (venue.isEmpty()) {
            return city;
        }
        if (city.isEmpty()) {
            return venue;
        }
        return venue + " \u00b7 " + city;
    }

    String groupLetter() {
        if (group == null) {
            return "";
        }
        String trimmed = group.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.endsWith("Group stage") || trimmed.endsWith("Gruppenphase")) {
            return "";
        }
        if (trimmed.startsWith("Group ")) {
            return trimmed.substring("Group ".length()).trim();
        }
        if (trimmed.length() == 1) {
            return trimmed;
        }
        int space = trimmed.lastIndexOf(' ');
        return space >= 0 ? trimmed.substring(space + 1) : trimmed;
    }

    String stageName(Context context) {
        if ("r16".equals(stage)) {
            return context.getString(R.string.round_r16);
        }
        if ("qf".equals(stage)) {
            return context.getString(R.string.round_quarter);
        }
        if ("sf".equals(stage)) {
            return context.getString(R.string.round_semi);
        }
        if ("third".equals(stage)) {
            return context.getString(R.string.round_third);
        }
        if ("final".equals(stage)) {
            return context.getString(R.string.round_final);
        }
        if ("group".equals(stage)) {
            return context.getString(R.string.stage_group);
        }
        return stageLabel.isEmpty() ? round : stageLabel;
    }

    String roundLabel(Context context) {
        if ("group".equals(stage)) {
            String letter = groupLetter();
            String groupLabel = TeamNames.groupLabel(context, letter);
            if (matchday > 0) {
                return context.getString(R.string.round_group_matchday, groupLabel, matchday);
            }
            return groupLabel;
        }
        return stageName(context);
    }

    String statusLine(Context context) {
        if (isLive()) {
            if (elapsed > 0) {
                return context.getString(R.string.status_live_minute, elapsed);
            }
            return context.getString(R.string.status_live);
        }
        if (isFinished()) {
            return context.getString(R.string.status_finished_line,
                    dateLineShort(context), context.getString(R.string.status_full_time));
        }
        return dateLine(context);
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

    String homeLabel(Context context) {
        return withFlag(homeCode, homeDisplayName(context));
    }

    String awayLabel(Context context) {
        return withFlag(awayCode, awayDisplayName(context));
    }

    String shareText(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append(scoreTitle(context)).append('\n');
        if (!dateLine(context).equals(context.getString(R.string.time_tbd))) {
            sb.append(dateLine(context)).append('\n');
        }
        String place = locationLine(context);
        if (!place.isEmpty()) {
            sb.append(place).append('\n');
        }
        if (!roundLabel(context).isEmpty()) {
            sb.append(roundLabel(context));
        }
        return sb.toString().trim();
    }

    private static String withFlag(String code, String name) {
        String flag = FlagEmoji.forCode(code);
        return flag.isEmpty() ? name : flag + "  " + name;
    }

    private static Locale appLocale(Context context) {
        return context.getResources().getConfiguration().locale;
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
