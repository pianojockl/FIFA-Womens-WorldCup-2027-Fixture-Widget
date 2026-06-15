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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MainActivity extends Activity {
    private FixtureRepository repository;
    private LinearLayout list;
    private TextView status;
    private Button allButton;
    private Button groupsButton;
    private Button scoresButton;
    private Button refreshButton;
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

        refreshButton = new Button(this);
        refreshButton.setText("\u21bb Refresh");   // ↻ Refresh
        refreshButton.setAllCaps(false);
        refreshButton.setTextSize(12);
        refreshButton.setBackgroundColor(Color.TRANSPARENT);
        refreshButton.setTextColor(color(R.color.accent));
        refreshButton.setPadding(dp(8), 0, 0, 0);
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                forceRefresh();
            }
        });
        actionRow.addView(refreshButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(actionRow, matchWrap());

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(0, dp(14), 0, dp(12));
        allButton    = filterButton("All",     "all");
        groupsButton = filterButton("Groups",  "groups");
        scoresButton = filterButton("Results", "scores");
        filterRow.addView(allButton,    buttonWeight());
        filterRow.addView(groupsButton, buttonWeight());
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
        forceRefresh();
    }

    private void forceRefresh() {
        status.setText("Downloading latest schedule\u2026");
        refreshButton.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final List<Fixture> updated = repository.refreshNow();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = updated;
                            refreshButton.setEnabled(true);
                            render();
                        }
                    });
                } catch (Exception exception) {
                    repository.saveError(exception.getMessage());
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = repository.cachedFixtures();
                            refreshButton.setEnabled(true);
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
        sortOrderButton.setText(scoresNewestFirst ? "\u2b06 Newest first" : "\u2b07 Oldest first");
    }

    // ── Render ───────────────────────────────────────────────────────────────

    private void render() {
        list.removeAllViews();
        updateFilterButtons();

        hideFinishedCheckbox.setVisibility("all".equals(filter)    ? View.VISIBLE : View.GONE);
        sortOrderButton.setVisibility(     "scores".equals(filter) ? View.VISIBLE : View.GONE);

        if ("groups".equals(filter)) {
            renderGroups();
            status.setText(repository.dataSourceLine());
            return;
        }

        List<Fixture> visible = filtered();
        if (visible.isEmpty()) {
            addEmptyState();
        } else {
            boolean expandable = "scores".equals(filter);
            for (Fixture fixture : visible) {
                list.addView(card(fixture, expandable), matchWrap());
            }
        }

        status.setText(repository.dataSourceLine());
    }

    private List<Fixture> filtered() {
        List<Fixture> visible = new ArrayList<>();
        for (Fixture fixture : fixtures) {
            if ("scores".equals(filter) && fixture.isUpcoming()) continue;
            if ("all".equals(filter) && hideFinished && fixture.isFinished()) continue;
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

    // ── Groups standings ─────────────────────────────────────────────────────

    private void renderGroups() {
        // Collect group-stage fixtures, keyed by group name (TreeMap → sorted A-L)
        TreeMap<String, List<Fixture>> byGroup = new TreeMap<>();
        for (Fixture f : fixtures) {
            if (f.group.isEmpty()) continue;
            if (!byGroup.containsKey(f.group)) {
                byGroup.put(f.group, new ArrayList<Fixture>());
            }
            byGroup.get(f.group).add(f);
        }
        if (byGroup.isEmpty()) {
            addEmptyState();
            return;
        }
        for (Map.Entry<String, List<Fixture>> entry : byGroup.entrySet()) {
            list.addView(groupCard(entry.getKey(), entry.getValue()), matchWrap());
        }
    }

    private View groupCard(String groupName, List<Fixture> groupFixtures) {
        // Column index constants
        final int P = 0, W = 1, D = 2, L = 3, GF = 4, GA = 5, PTS = 6;

        // Initialize a stats array [P, W, D, L, GF, GA, Pts] for every team
        // Use LinkedHashMap so first-encountered order is preserved before sort
        LinkedHashMap<String, int[]> stats = new LinkedHashMap<>();
        for (Fixture f : groupFixtures) {
            if (!f.homeName.isEmpty() && !stats.containsKey(f.homeName))
                stats.put(f.homeName, new int[7]);
            if (!f.awayName.isEmpty() && !stats.containsKey(f.awayName))
                stats.put(f.awayName, new int[7]);
        }

        // Accumulate results for played matches
        for (Fixture f : groupFixtures) {
            if (f.homeGoals < 0 || f.awayGoals < 0) continue;
            int[] home = stats.get(f.homeName);
            int[] away = stats.get(f.awayName);
            if (home == null || away == null) continue;

            home[P]++; away[P]++;
            home[GF] += f.homeGoals; home[GA] += f.awayGoals;
            away[GF] += f.awayGoals; away[GA] += f.homeGoals;

            if (f.homeGoals > f.awayGoals) {
                home[W]++; home[PTS] += 3;   // Win = +3 pts
                away[L]++;                    // Loss = 0 pts
            } else if (f.homeGoals == f.awayGoals) {
                home[D]++; home[PTS]++;       // Draw = +1 pt
                away[D]++; away[PTS]++;
            } else {
                away[W]++; away[PTS] += 3;
                home[L]++;                    // Loss = 0 pts
            }
        }

        // Sort: Pts desc → GD desc → GF desc
        List<Map.Entry<String, int[]>> sorted = new ArrayList<>(stats.entrySet());
        Collections.sort(sorted, new Comparator<Map.Entry<String, int[]>>() {
            @Override
            public int compare(Map.Entry<String, int[]> x, Map.Entry<String, int[]> y) {
                int[] sx = x.getValue(), sy = y.getValue();
                if (sy[PTS] != sx[PTS]) return sy[PTS] - sx[PTS];
                int gdX = sx[GF] - sx[GA], gdY = sy[GF] - sy[GA];
                if (gdY != gdX) return gdY - gdX;
                return sy[GF] - sx[GF];
            }
        });

        // ── Build card ──
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.panel_background);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        // Group title
        TextView titleView = text(groupName, 14, R.color.gold, true);
        titleView.setPadding(0, 0, 0, dp(6));
        card.addView(titleView, matchWrap());

        // Header row
        card.addView(standingsRow(0, "Team", "MP", "W", "D", "L", "GD", "Pts"), matchWrap());

        // Thin divider
        View divider = new View(this);
        divider.setBackgroundColor(color(R.color.line));
        LinearLayout.LayoutParams divParams =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divParams.setMargins(0, dp(3), 0, dp(3));
        card.addView(divider, divParams);

        // Team rows
        int rank = 1;
        for (Map.Entry<String, int[]> entry : sorted) {
            int[] s = entry.getValue();
            int gd = s[GF] - s[GA];
            card.addView(standingsRow(rank, entry.getKey(),
                    String.valueOf(s[P]),
                    String.valueOf(s[W]),
                    String.valueOf(s[D]),
                    String.valueOf(s[L]),
                    (gd > 0 ? "+" : "") + gd,
                    String.valueOf(s[PTS])), matchWrap());
            rank++;
        }

        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);
        return card;
    }

    /**
     * Builds one row of the standings table.
     *
     * @param rank  0 = header row, 1-4 = team row
     */
    private View standingsRow(int rank, String team,
                               String mp, String w, String d, String l, String gd, String pts) {
        boolean isHeader = (rank == 0);
        int sp   = isHeader ? 11 : 13;
        int nameColor = isHeader ? R.color.muted : R.color.ink;

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(isHeader ? 0 : 3), 0, dp(isHeader ? 0 : 3));

        // Rank column
        TextView rankView = text(isHeader ? "" : String.valueOf(rank), sp, R.color.muted, false);
        rankView.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        row.addView(rankView, new LinearLayout.LayoutParams(dp(18), LinearLayout.LayoutParams.WRAP_CONTENT));

        // Spacer
        row.addView(new View(this), new LinearLayout.LayoutParams(dp(6), 1));

        // Team name (flag + name), flexible width
        String teamLabel = isHeader ? team
                : (FlagEmoji.forTeam(team).isEmpty()
                        ? team
                        : FlagEmoji.forTeam(team) + "  " + team);
        TextView teamView = text(teamLabel, sp, nameColor, !isHeader);
        teamView.setSingleLine(true);
        teamView.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(teamView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        // Stat columns: MP  W  D  L  GD  Pts
        // Header row → muted, not bold.  Data rows → ink; last column (Pts) is bold.
        int[] colWidths  = {dp(26), dp(26), dp(26), dp(26), dp(32), dp(34)};
        String[] colVals = {mp, w, d, l, gd, pts};
        for (int i = 0; i < colVals.length; i++) {
            boolean colBold  = !isHeader && (i == colVals.length - 1);
            int     colColor = isHeader ? R.color.muted : R.color.ink;
            TextView cv = text(colVals[i], sp, colColor, colBold);
            cv.setGravity(Gravity.CENTER);
            row.addView(cv, new LinearLayout.LayoutParams(colWidths[i],
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        return row;
    }

    // ── Fixture card ─────────────────────────────────────────────────────────

    private View card(final Fixture fixture, boolean expandable) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.panel_background);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        // Status / date line
        TextView dateView = text(fixture.statusLine(), 13,
                fixture.isLive() ? R.color.accent_dark : R.color.muted, false);
        card.addView(dateView, matchWrap());

        // Match row: [🏳 HomeTeam  X]  [–]  [Y  AwayTeam 🏳]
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
        homeView.setEllipsize(TextUtils.TruncateAt.END);
        matchRow.addView(homeView,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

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
        awayView.setEllipsize(TextUtils.TruncateAt.START);
        matchRow.addView(awayView,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        card.addView(matchRow, matchWrap());

        // Venue / location
        TextView location = text(fixture.locationLine(), 13, R.color.muted, false);
        card.addView(location, matchWrap());

        // Round label
        if (!fixture.round.isEmpty()) {
            TextView round = text(fixture.round, 12, R.color.gold, true);
            round.setPadding(0, dp(6), 0, 0);
            card.addView(round, matchWrap());
        }

        // ── Expandable goalscorer section (Results view only) ──
        if (expandable && fixture.isFinished()) {
            // Goals panel — initially collapsed
            final LinearLayout goalsPanel = new LinearLayout(this);
            goalsPanel.setOrientation(LinearLayout.HORIZONTAL);
            goalsPanel.setVisibility(View.GONE);
            goalsPanel.setPadding(0, dp(8), 0, dp(2));

            // Home scorers (left-aligned)
            LinearLayout homeCol = new LinearLayout(this);
            homeCol.setOrientation(LinearLayout.VERTICAL);
            if (fixture.homeScorers.isEmpty()) {
                homeCol.addView(text("\u2014", 12, R.color.muted, false), matchWrap());
            } else {
                for (GoalEvent g : fixture.homeScorers) {
                    homeCol.addView(text(g.label(), 12, R.color.ink, false), matchWrap());
                }
            }
            goalsPanel.addView(homeCol,
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            // Central divider
            TextView pipe = text("|", 12, R.color.line, false);
            pipe.setGravity(Gravity.CENTER_HORIZONTAL);
            pipe.setPadding(dp(4), 0, dp(4), 0);
            goalsPanel.addView(pipe, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            // Away scorers (right-aligned)
            LinearLayout awayCol = new LinearLayout(this);
            awayCol.setOrientation(LinearLayout.VERTICAL);
            if (fixture.awayScorers.isEmpty()) {
                TextView dash = text("\u2014", 12, R.color.muted, false);
                dash.setGravity(Gravity.END);
                awayCol.addView(dash, matchWrap());
            } else {
                for (GoalEvent g : fixture.awayScorers) {
                    TextView gv = text(g.label(), 12, R.color.ink, false);
                    gv.setGravity(Gravity.END);
                    awayCol.addView(gv, matchWrap());
                }
            }
            goalsPanel.addView(awayCol,
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            // Toggle button
            final Button goalsToggle = new Button(this);
            goalsToggle.setAllCaps(false);
            goalsToggle.setTextSize(11);
            goalsToggle.setBackgroundColor(Color.TRANSPARENT);
            goalsToggle.setTextColor(color(R.color.accent));
            goalsToggle.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            goalsToggle.setPadding(0, dp(6), 0, 0);
            goalsToggle.setText("\u25bc Goals");   // ▼ Goals
            goalsToggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean expanded = goalsPanel.getVisibility() == View.VISIBLE;
                    goalsPanel.setVisibility(expanded ? View.GONE : View.VISIBLE);
                    goalsToggle.setText(expanded ? "\u25bc Goals" : "\u25b2 Goals");
                }
            });

            card.addView(goalsToggle, matchWrap());
            card.addView(goalsPanel,  matchWrap());
        }

        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);
        return card;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void addEmptyState() {
        TextView empty = text("No fixtures match this view yet.", 16, R.color.muted, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(40), dp(20), dp(40));
        list.addView(empty, matchWrap());
    }

    private void updateFilterButtons() {
        styleFilter(allButton,    "all".equals(filter));
        styleFilter(groupsButton, "groups".equals(filter));
        styleFilter(scoresButton, "scores".equals(filter));
    }

    private void styleFilter(Button button, boolean selected) {
        button.setTextColor(selected ? Color.WHITE : color(R.color.ink));
        button.setBackgroundColor(selected ? color(R.color.accent) : color(R.color.panel));
    }

    private TextView text(String value, int sp, int colorRes, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color(colorRes));
        tv.setIncludeFontPadding(true);
        if (bold) tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return tv;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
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
