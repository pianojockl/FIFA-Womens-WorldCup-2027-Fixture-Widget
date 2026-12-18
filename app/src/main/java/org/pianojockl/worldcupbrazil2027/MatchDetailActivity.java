package org.pianojockl.worldcupbrazil2027;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.List;

public final class MatchDetailActivity extends AppCompatActivity {
    private static final String EXTRA_MATCH_ID = "match_id";
    private static final String EXTRA_MATCH_NUMBER = "match_number";

    private LinearLayout detailContent;

    static Intent createIntent(Context context, Fixture fixture) {
        Intent intent = new Intent(context, MatchDetailActivity.class);
        intent.putExtra(EXTRA_MATCH_ID, fixture.matchId);
        intent.putExtra(EXTRA_MATCH_NUMBER, fixture.number);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        EdgeToEdge.apply(this, findViewById(R.id.root), findViewById(R.id.appBar));
        detailContent = findViewById(R.id.detailContent);

        Fixture fixture = findFixture();
        if (fixture == null) {
            addLine(detailContent, getString(R.string.match_details_not_found),
                    14, R.color.md_on_surface_variant, false, 24, 0);
            return;
        }
        if (getSupportActionBar() != null && fixture.number > 0) {
            getSupportActionBar().setSubtitle(getString(R.string.match_number, fixture.number));
        }
        render(fixture);
    }

    private Fixture findFixture() {
        Intent intent = getIntent();
        String matchId = intent == null ? "" : intent.getStringExtra(EXTRA_MATCH_ID);
        int number = intent == null ? 0 : intent.getIntExtra(EXTRA_MATCH_NUMBER, 0);
        if (matchId == null) {
            matchId = "";
        }
        for (Fixture fixture : new FixtureRepository(this).cachedFixtures()) {
            if (!matchId.isEmpty() && matchId.equals(fixture.matchId)) {
                return fixture;
            }
            if (matchId.isEmpty() && number > 0 && fixture.number == number) {
                return fixture;
            }
        }
        return null;
    }

    private void render(Fixture fixture) {
        detailContent.removeAllViews();
        addHeaderCard(fixture);
        addGoalsCard(fixture);
        addLineupsCard(fixture);
        addEventsCard(fixture);
        addStatsCard(fixture);
    }

    private void addHeaderCard(Fixture fixture) {
        LinearLayout content = addCard();
        addLine(content, fixture.roundLabel(this), 12, R.color.md_primary, true, 0, 0);
        addLine(content, fixture.scoreTitle(this), 20, R.color.md_on_surface, true, 4, 0);
        addLine(content, fixture.statusLine(this), 13, R.color.md_on_surface_variant, false, 4, 0);
        addLine(content, fixture.locationLine(this), 13, R.color.md_on_surface_variant, false, 2, 0);
        if (fixture.hasPenalties()) {
            addLine(content, fixture.scoreText(this), 13, R.color.md_on_surface_variant, false, 2, 0);
        }
    }

    private void addGoalsCard(Fixture fixture) {
        if (fixture.homeScorers.isEmpty() && fixture.awayScorers.isEmpty()) {
            return;
        }
        LinearLayout content = addCard();
        addLine(content, getString(R.string.match_details_goals), 16, R.color.md_on_surface, true, 0, 0);
        if (!fixture.homeScorers.isEmpty()) {
            addLine(content, fixture.homeLabel(this), 13, R.color.md_on_surface, true, 8, 0);
            addGoalLines(content, fixture.homeScorers);
        }
        if (!fixture.awayScorers.isEmpty()) {
            addLine(content, fixture.awayLabel(this), 13, R.color.md_on_surface, true, 8, 0);
            addGoalLines(content, fixture.awayScorers);
        }
    }

    private void addGoalLines(LinearLayout content, List<GoalEvent> goals) {
        for (GoalEvent goal : goals) {
            addLine(content, goal.label(this), 13, R.color.md_on_surface_variant, false, 2, 0);
        }
    }

    private void addLineupsCard(Fixture fixture) {
        LinearLayout content = addCard();
        addLine(content, getString(R.string.match_details_lineups), 16, R.color.md_on_surface, true, 0, 0);
        if (fixture.detail == null || !fixture.detail.hasLineups()) {
            addLine(content, getString(R.string.lineups_not_available),
                    13, R.color.md_on_surface_variant, false, 8, 0);
            return;
        }
        boolean first = true;
        if (fixture.detail.homeLineup != null && fixture.detail.homeLineup.hasPlayers()) {
            addTeamLineup(content, fixture.homeLabel(this), fixture.detail.homeLineup, first);
            first = false;
        }
        if (fixture.detail.awayLineup != null && fixture.detail.awayLineup.hasPlayers()) {
            addTeamLineup(content, fixture.awayLabel(this), fixture.detail.awayLineup, first);
        }
    }

    private void addTeamLineup(LinearLayout content, String teamLabel, TeamLineup lineup, boolean first) {
        addLine(content, teamLabel, 15, R.color.md_primary, true, first ? 10 : 18, 0);
        if (!lineup.formation.isEmpty()) {
            addLine(content, getString(R.string.formation_format, lineup.formation),
                    12, R.color.md_on_surface_variant, false, 2, 0);
        }
        if (!lineup.starters.isEmpty()) {
            addLine(content, getString(R.string.starting_xi), 12, R.color.md_on_surface, true, 8, 0);
            for (LineupPlayer player : lineup.starters) {
                addLine(content, "   " + player.label(), 13, R.color.md_on_surface_variant, false, 2, 0);
            }
        }
        if (!lineup.substitutes.isEmpty()) {
            addLine(content, getString(R.string.substitutes), 12, R.color.md_on_surface, true, 8, 0);
            for (LineupPlayer player : lineup.substitutes) {
                addLine(content, "   " + player.label(), 13, R.color.md_on_surface_variant, false, 2, 0);
            }
        }
    }

    private void addEventsCard(Fixture fixture) {
        if (fixture.detail == null) {
            return;
        }
        List<CardEvent> cards = fixture.detail.cards;
        List<SubstitutionEvent> substitutions = fixture.detail.substitutions;
        if (cards.isEmpty() && substitutions.isEmpty()) {
            return;
        }
        LinearLayout content = addCard();
        addLine(content, getString(R.string.match_details_events), 16, R.color.md_on_surface, true, 0, 0);
        if (!cards.isEmpty()) {
            addLine(content, getString(R.string.match_details_cards),
                    12, R.color.md_on_surface, true, 8, 0);
            for (CardEvent card : cards) {
                String teamName = card.team == 1
                        ? fixture.homeDisplayName(this) : fixture.awayDisplayName(this);
                String cardLabel = getString(card.isYellow() ? R.string.card_yellow : R.string.card_red);
                addLine(content, getString(R.string.card_event_format,
                        card.minute, card.name, teamName, cardLabel),
                        13, R.color.md_on_surface_variant, false, 2, 0);
            }
        }
        if (!substitutions.isEmpty()) {
            addLine(content, getString(R.string.match_details_substitutions),
                    12, R.color.md_on_surface, true, 8, 0);
            for (SubstitutionEvent sub : substitutions) {
                String teamName = sub.team == 1
                        ? fixture.homeDisplayName(this) : fixture.awayDisplayName(this);
                addLine(content, getString(R.string.substitution_event_format,
                        sub.minute, sub.playerOn, sub.playerOff, teamName),
                        13, R.color.md_on_surface_variant, false, 2, 0);
            }
        }
    }

    private void addStatsCard(Fixture fixture) {
        if (fixture.detail == null || !fixture.detail.hasStats()) {
            return;
        }
        MatchDetail detail = fixture.detail;
        LinearLayout content = addCard();
        addLine(content, getString(R.string.match_details_stats), 16, R.color.md_on_surface, true, 0, 0);
        if (detail.possessionHome >= 0f && detail.possessionAway >= 0f) {
            addLine(content, getString(R.string.stat_possession_format,
                    Math.round(detail.possessionHome) + "%",
                    Math.round(detail.possessionAway) + "%"),
                    13, R.color.md_on_surface_variant, false, 8, 0);
        }
        if (detail.attendance > 0) {
            addLine(content, getString(R.string.stat_attendance_format,
                    NumberFormat.getIntegerInstance().format(detail.attendance)),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
        if (!detail.weatherDescription.isEmpty()) {
            addLine(content, getString(R.string.stat_weather_format, detail.weatherDescription),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
        if (!detail.temperature.isEmpty()) {
            addLine(content, getString(R.string.stat_temperature_format, detail.temperature),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
        if (!detail.humidity.isEmpty()) {
            addLine(content, getString(R.string.stat_humidity_format, detail.humidity),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
        if (!detail.windSpeed.isEmpty()) {
            addLine(content, getString(R.string.stat_wind_format, detail.windSpeed),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
        if (!detail.referee.isEmpty()) {
            addLine(content, getString(R.string.stat_referee_format, detail.referee),
                    13, R.color.md_on_surface_variant, false, 4, 0);
        }
    }

    private LinearLayout addCard() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.md_surface));
        card.setRadius(dp(18));
        card.setCardElevation(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.md_outline_variant));
        card.setStrokeWidth(dp(1));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        detailContent.addView(card);
        return content;
    }

    private void addLine(LinearLayout parent, CharSequence text, float sizeSp, int colorRes,
                         boolean bold, int topDp, int bottomDp) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sizeSp);
        view.setTextColor(ContextCompat.getColor(this, colorRes));
        view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        view.setPadding(0, dp(topDp), 0, dp(bottomDp));
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
