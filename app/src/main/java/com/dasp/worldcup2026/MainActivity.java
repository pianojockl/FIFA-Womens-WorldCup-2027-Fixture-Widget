package com.dasp.worldcup2026;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private FixtureRepository repository;
    private LinearLayout list;
    private TextView status;
    private Button allButton;
    private Button todayButton;
    private Button scoresButton;
    private String filter = "all";
    private List<Fixture> fixtures = new ArrayList<>();
    private boolean hideFinished = true;
    private boolean scoresNewestFirst = true;
    private CheckBox hideFinishedCheckbox;
    private Button sortOrderButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new FixtureRepository(this);
        AppUpdateScheduler.schedule(this);
        setContentView(createContent());
        fixtures = repository.cachedFixtures();
        render();
        refreshIfNeeded();
    }

    private View createContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(color(R.color.surface));
        root.setPadding(dp(18), dp(18), dp(18), dp(12));

        TextView title = text("2026 Football Fixtures", 25, R.color.ink, true);
        root.addView(title, matchWrap());

        TextView subtitle = text("Daily openfootball updates and home-screen widgets", 14, R.color.muted, false);
        subtitle.setPadding(0, dp(4), 0, dp(14));
        root.addView(subtitle, matchWrap());

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        status = text(repository.dataSourceLine(), 12, R.color.muted, false);
        status.setSingleLine(false);
        actionRow.addView(status, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        root.addView(actionRow, matchWrap());

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(0, dp(14), 0, dp(12));
        allButton = filterButton("All", "all");
        todayButton = filterButton("Today", "today");
        scoresButton = filterButton("Results", "scores");
        filterRow.addView(allButton, buttonWeight());
        filterRow.addView(todayButton, buttonWeight());
        filterRow.addView(scoresButton, buttonWeight());
        root.addView(filterRow, matchWrap());

        // "Hide finished" checkbox — shown only in "All" view
        hideFinishedCheckbox = new CheckBox(this);
        hideFinishedCheckbox.setText("Hide finished");
        hideFinishedCheckbox.setTextColor(color(R.color.ink));
        hideFinishedCheckbox.setChecked(hideFinished);
        hideFinishedCheckbox.setPadding(dp(2), 0, 0, dp(8));
        hideFinishedCheckbox.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                hideFinished = isChecked;
                render();
            }
        });
        root.addView(hideFinishedCheckbox, matchWrap());

        // Sort-order button — shown only in "Results" view
        sortOrderButton = new Button(this);
        sortOrderButton.setAllCaps(false);
        sortOrderButton.setTextSize(12);
        sortOrderButton.setPadding(dp(4), 0, dp(4), dp(8));
        sortOrderButton.setBackgroundColor(Color.TRANSPARENT);
        sortOrderButton.setTextColor(color(R.color.accent));
        updateSortOrderButtonLabel();
        sortOrderButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scoresNewestFirst = !scoresNewestFirst;
                updateSortOrderButtonLabel();
                render();
            }
        });
        LinearLayout.LayoutParams sortParams = matchWrap();
        sortParams.gravity = Gravity.START;
        root.addView(sortOrderButton, sortParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    private void refreshIfNeeded() {
        if (!repository.isStale()) {
            return;
        }
        status.setText("Checking for today's schedule update...");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final List<Fixture> updated = repository.refreshIfStale();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = updated;
                            render();
                        }
                    });
                } catch (Exception exception) {
                    repository.saveError(exception.getMessage());
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = repository.cachedFixtures();
                            render();
                        }
                    });
                }
            }
        }).start();
    }

    private Button filterButton(String label, final String value) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filter = value;
                render();
            }
        });
        return button;
    }

    private void updateSortOrderButtonLabel() {
        sortOrderButton.setText(scoresNewestFirst ? "⬆ Newest first" : "⬇ Oldest first");
    }

    private void render() {
        list.removeAllViews();
        updateFilterButtons();

        // Show/hide the auxiliary controls based on active filter
        hideFinishedCheckbox.setVisibility("all".equals(filter) ? View.VISIBLE : View.GONE);
        sortOrderButton.setVisibility("scores".equals(filter) ? View.VISIBLE : View.GONE);

        List<Fixture> visible = filtered();
        if (visible.isEmpty()) {
            addEmptyState();
        } else {
            for (Fixture fixture : visible) {
                list.addView(card(fixture), matchWrap());
            }
        }

        status.setText(repository.dataSourceLine());
    }

    private List<Fixture> filtered() {
        List<Fixture> visible = new ArrayList<>();
        long now = System.currentTimeMillis();
        Date today = new Date(now);
        DateFormat dayFormat = DateFormat.getDateInstance(DateFormat.SHORT, Locale.getDefault());
        String todayText = dayFormat.format(today);
        for (Fixture fixture : fixtures) {
            if ("scores".equals(filter) && fixture.isUpcoming()) {
                continue;
            }
            if ("today".equals(filter)) {
                Date fixtureDate = new Date(fixture.timestampSeconds * 1000L);
                if (!todayText.equals(dayFormat.format(fixtureDate))) {
                    continue;
                }
            }
            if ("all".equals(filter) && hideFinished && fixture.isFinished()) {
                continue;
            }
            visible.add(fixture);
        }
        if ("scores".equals(filter)) {
            Collections.sort(visible, new Comparator<Fixture>() {
                @Override
                public int compare(Fixture a, Fixture b) {
                    int cmp = Long.compare(b.timestampSeconds, a.timestampSeconds);
                    return scoresNewestFirst ? cmp : -cmp;
                }
            });
        }
        return visible;
    }

    private View card(Fixture fixture) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.panel_background);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView date = text(fixture.statusLine(), 13, fixture.isLive() ? R.color.accent_dark : R.color.muted, false);
        card.addView(date, matchWrap());

        // Match row: [🏳 HomeTeam  X]  [–]  [Y  AwayTeam 🏳]
        // Left and right views share equal weight so the separator stays exactly centred.
        LinearLayout matchRow = new LinearLayout(this);
        matchRow.setOrientation(LinearLayout.HORIZONTAL);
        matchRow.setGravity(Gravity.CENTER_VERTICAL);
        matchRow.setPadding(0, dp(6), 0, dp(6));

        String homeFlag = FlagEmoji.forTeam(fixture.homeName);
        String awayFlag = FlagEmoji.forTeam(fixture.awayName);
        String home = fixture.homeName.isEmpty() ? "TBD" : fixture.homeName;
        String away = fixture.awayName.isEmpty() ? "TBD" : fixture.awayName;

        String homeText, awayText, sepText;
        if (fixture.homeGoals >= 0 && fixture.awayGoals >= 0) {
            homeText = (homeFlag.isEmpty() ? "" : homeFlag + "  ") + home + "  " + fixture.homeGoals;
            sepText  = "\u2013"; // en-dash
            awayText = fixture.awayGoals + "  " + away + (awayFlag.isEmpty() ? "" : "  " + awayFlag);
        } else {
            homeText = (homeFlag.isEmpty() ? "" : homeFlag + "  ") + home;
            sepText  = "vs";
            awayText = away + (awayFlag.isEmpty() ? "" : "  " + awayFlag);
        }

        TextView homeView = new TextView(this);
        homeView.setText(homeText);
        homeView.setTextSize(16);
        homeView.setTextColor(color(R.color.ink));
        homeView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        homeView.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        homeView.setSingleLine(true);
        homeView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        matchRow.addView(homeView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView sepView = new TextView(this);
        sepView.setText(sepText);
        sepView.setTextSize(16);
        sepView.setTextColor(color(R.color.ink));
        sepView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        sepView.setGravity(Gravity.CENTER);
        sepView.setPadding(dp(8), 0, dp(8), 0);
        matchRow.addView(sepView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView awayView = new TextView(this);
        awayView.setText(awayText);
        awayView.setTextSize(16);
        awayView.setTextColor(color(R.color.ink));
        awayView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        awayView.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        awayView.setSingleLine(true);
        awayView.setEllipsize(android.text.TextUtils.TruncateAt.START);
        matchRow.addView(awayView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        card.addView(matchRow, matchWrap());

        TextView location = text(fixture.locationLine(), 13, R.color.muted, false);
        card.addView(location, matchWrap());

        if (!fixture.round.isEmpty()) {
            TextView round = text(fixture.round, 12, R.color.gold, true);
            round.setPadding(0, dp(6), 0, 0);
            card.addView(round, matchWrap());
        }

        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);
        return card;
    }

    private void addEmptyState() {
        TextView empty = text("No fixtures match this view yet.", 16, R.color.muted, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(40), dp(20), dp(40));
        list.addView(empty, matchWrap());
    }

    private void updateFilterButtons() {
        styleFilter(allButton, "all".equals(filter));
        styleFilter(todayButton, "today".equals(filter));
        styleFilter(scoresButton, "scores".equals(filter));
    }

    private void styleFilter(Button button, boolean selected) {
        button.setTextColor(selected ? Color.WHITE : color(R.color.ink));
        button.setBackgroundColor(selected ? color(R.color.accent) : color(R.color.panel));
    }

    private TextView text(String value, int sp, int colorRes, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(sp);
        text.setTextColor(color(colorRes));
        text.setIncludeFontPadding(true);
        if (bold) {
            text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        }
        return text;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams buttonWeight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(38), 1);
        params.setMargins(dp(3), 0, dp(3), 0);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int color(int resId) {
        return getResources().getColor(resId);
    }
}
