package org.pianojockl.worldcupbrazil2027;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.CalendarContract;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;

public final class MainActivity extends AppCompatActivity {
    private static final String FILTER_ALL = "all";
    private static final String FILTER_GROUPS = "groups";
    private static final String FILTER_RESULTS = "results";
    private static final String FILTER_BRACKET = "bracket";
    private static final String FILTER_FAVORITES = "favorites";

    private FixtureRepository repository;

    private View heroCard;
    private TextView heroLabel;
    private TextView heroCountdown;
    private TextView heroTeams;
    private TextView heroDate;
    private TextView heroVenue;
    private View controlsRow;
    private TextView statusText;
    private MaterialCheckBox hideFinishedCheckbox;
    private TextView sortButton;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView fixtureRecycler;
    private RecyclerView groupRecycler;
    private View bracketScroll;
    private LinearLayout bracketContainer;
    private TextView emptyView;
    private ChipGroup filterChips;

    private FixtureAdapter fixtureAdapter;
    private GroupAdapter groupAdapter;

    private List<Fixture> fixtures = new ArrayList<>();
    private List<Team> teams = new ArrayList<>();
    private Set<String> favorites = new HashSet<>();
    private final Set<Long> expandedGoals = new HashSet<>();

    private String filter = FILTER_ALL;
    private boolean hideFinished = true;
    private boolean newestFirst = true;
    private boolean refreshing = false;
    private Fixture heroFixture;

    private final Handler tickerHandler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateCountdown();
            tickerHandler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new FixtureRepository(this);
        favorites = FavoriteStore.get(this);
        hideFinished = AppPreferences.isHideFinished(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        bindViews();
        EdgeToEdge.apply(this, findViewById(R.id.root), findViewById(R.id.appBar));
        setupFilterChips();
        setupControls();
        setupRecyclers();

        AppUpdateScheduler.schedule(this);
        fixtures = repository.cachedFixtures();
        teams = repository.cachedTeams();
        render();
        refreshIfNeeded();
    }

    private void bindViews() {
        heroCard = findViewById(R.id.heroCard);
        heroLabel = findViewById(R.id.heroLabel);
        heroCountdown = findViewById(R.id.heroCountdown);
        heroTeams = findViewById(R.id.heroTeams);
        heroDate = findViewById(R.id.heroDate);
        heroVenue = findViewById(R.id.heroVenue);
        controlsRow = findViewById(R.id.controlsRow);
        statusText = findViewById(R.id.statusText);
        hideFinishedCheckbox = findViewById(R.id.hideFinishedCheckbox);
        sortButton = findViewById(R.id.sortButton);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        fixtureRecycler = findViewById(R.id.fixtureRecycler);
        groupRecycler = findViewById(R.id.groupRecycler);
        bracketScroll = findViewById(R.id.bracketScroll);
        bracketContainer = findViewById(R.id.bracketContainer);
        emptyView = findViewById(R.id.emptyView);
        filterChips = findViewById(R.id.filterChips);

        heroCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (heroFixture != null) {
                    openMatchDetail(heroFixture);
                }
            }
        });
    }

    private void setupFilterChips() {
        filterChips.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup group, @NonNull List<Integer> checkedIds) {
                if (checkedIds.isEmpty()) {
                    return;
                }
                int checked = checkedIds.get(0);
                if (checked == R.id.chipGroups) {
                    filter = FILTER_GROUPS;
                } else if (checked == R.id.chipResults) {
                    filter = FILTER_RESULTS;
                } else if (checked == R.id.chipBracket) {
                    filter = FILTER_BRACKET;
                } else if (checked == R.id.chipFavorites) {
                    filter = FILTER_FAVORITES;
                } else {
                    filter = FILTER_ALL;
                }
                render();
            }
        });
    }

    private void setupControls() {
        hideFinishedCheckbox.setVisibility(View.VISIBLE);
        hideFinishedCheckbox.setChecked(hideFinished);
        hideFinishedCheckbox.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                hideFinished = isChecked;
                AppPreferences.setHideFinished(MainActivity.this, isChecked);
                render();
            }
        });

        sortButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                newestFirst = !newestFirst;
                render();
            }
        });

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                forceRefresh(true);
            }
        });
    }

    private void setupRecyclers() {
        fixtureRecycler.setLayoutManager(new LinearLayoutManager(this));
        fixtureAdapter = new FixtureAdapter();
        fixtureRecycler.setAdapter(fixtureAdapter);

        groupRecycler.setLayoutManager(new LinearLayoutManager(this));
        groupAdapter = new GroupAdapter();
        groupRecycler.setAdapter(groupAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_favorites) {
            showFavoritesDialog();
            return true;
        }
        if (id == R.id.action_refresh) {
            forceRefresh(true);
            return true;
        }
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideFinished = AppPreferences.isHideFinished(this);
        favorites = FavoriteStore.get(this);
        tickerHandler.removeCallbacks(ticker);
        tickerHandler.post(ticker);
        if (fixtures != null) {
            render();
        }
    }

    @Override
    protected void onPause() {
        tickerHandler.removeCallbacks(ticker);
        super.onPause();
    }

    private void refreshIfNeeded() {
        if (!repository.isStale()) {
            updateStatusLine();
            return;
        }
        forceRefresh(false);
    }

    private void forceRefresh(final boolean manual) {
        if (refreshing) {
            swipeRefresh.setRefreshing(false);
            return;
        }
        refreshing = true;
        updateStatusLine();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final List<Fixture> updated = repository.refreshNow();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = updated;
                            teams = repository.cachedTeams();
                            refreshing = false;
                            swipeRefresh.setRefreshing(false);
                            render();
                            if (manual) {
                                Toast.makeText(MainActivity.this, R.string.toast_updated, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } catch (final Exception exception) {
                    repository.saveError(exception.getMessage());
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            fixtures = repository.cachedFixtures();
                            refreshing = false;
                            swipeRefresh.setRefreshing(false);
                            render();
                            if (manual) {
                                String message = exception.getMessage();
                                if (message == null || message.trim().isEmpty()) {
                                    message = exception.getClass().getSimpleName();
                                }
                                Toast.makeText(
                                        MainActivity.this,
                                        getString(R.string.toast_update_failed, message),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void updateStatusLine() {
        if (refreshing) {
            statusText.setText(R.string.status_downloading);
        } else {
            statusText.setText(repository.dataSourceLine());
        }
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    private void render() {
        updateHero();
        updateControls();
        updateStatusLine();

        boolean groupsMode = FILTER_GROUPS.equals(filter);
        boolean bracketMode = FILTER_BRACKET.equals(filter);

        if (groupsMode) {
            swipeRefresh.setVisibility(View.GONE);
            groupRecycler.setVisibility(View.VISIBLE);
            bracketScroll.setVisibility(View.GONE);
            renderGroups();
            return;
        }
        if (bracketMode) {
            swipeRefresh.setVisibility(View.GONE);
            groupRecycler.setVisibility(View.GONE);
            bracketScroll.setVisibility(View.VISIBLE);
            renderBracket();
            return;
        }

        groupRecycler.setVisibility(View.GONE);
        bracketScroll.setVisibility(View.GONE);
        swipeRefresh.setVisibility(View.VISIBLE);

        List<Fixture> visible = filteredFixtures();
        fixtureAdapter.setItems(visible);
        if (visible.isEmpty()) {
            emptyView.setText(emptyMessage());
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }

    private void updateControls() {
        boolean showHideFinished = FILTER_ALL.equals(filter) || FILTER_FAVORITES.equals(filter);
        hideFinishedCheckbox.setVisibility(showHideFinished ? View.VISIBLE : View.GONE);
        hideFinishedCheckbox.setChecked(hideFinished);
        sortButton.setVisibility(FILTER_RESULTS.equals(filter) ? View.VISIBLE : View.GONE);
        sortButton.setText(newestFirst ? R.string.sort_newest : R.string.sort_oldest);
        controlsRow.setVisibility(View.VISIBLE);
    }

    private int emptyMessage() {
        if (FILTER_RESULTS.equals(filter)) {
            return R.string.empty_results;
        }
        if (FILTER_FAVORITES.equals(filter)) {
            return favorites.isEmpty() ? R.string.empty_favorites : R.string.empty_no_matches;
        }
        return R.string.empty_no_matches;
    }

    private void updateHero() {
        long nowSeconds = System.currentTimeMillis() / 1000L;
        Fixture live = null;
        Fixture nextUpcoming = null;
        Fixture latestFinished = null;
        for (Fixture fixture : fixtures) {
            if (fixture.isLive()) {
                if (live == null) {
                    live = fixture;
                }
            } else if (fixture.isUpcoming()) {
                if (fixture.timestampSeconds >= nowSeconds) {
                    if (nextUpcoming == null || fixture.timestampSeconds < nextUpcoming.timestampSeconds) {
                        nextUpcoming = fixture;
                    }
                }
            } else if (fixture.isFinished()) {
                if (fixture.timestampSeconds <= nowSeconds) {
                    if (latestFinished == null || fixture.timestampSeconds > latestFinished.timestampSeconds) {
                        latestFinished = fixture;
                    }
                }
            }
        }

        heroFixture = live != null ? live : (nextUpcoming != null ? nextUpcoming : latestFinished);
        if (heroFixture == null) {
            heroCard.setVisibility(View.GONE);
            return;
        }
        heroCard.setVisibility(View.VISIBLE);

        if (heroFixture.isLive()) {
            heroLabel.setText(R.string.hero_label_live);
            heroCountdown.setText(heroFixture.elapsed > 0
                    ? heroFixture.elapsed + "'"
                    : getString(R.string.hero_label_live));
        } else if (heroFixture.isFinished()) {
            heroLabel.setText(R.string.hero_label_finished);
            heroCountdown.setText(heroFixture.scoreText(this));
        } else {
            heroLabel.setText(R.string.hero_label_next);
        }

        heroTeams.setText(getString(R.string.match_title_format,
                heroFixture.homeLabel(this), heroFixture.awayLabel(this)));
        String round = heroFixture.roundLabel(this);
        heroDate.setText(heroFixture.dateLine(this) + (round.isEmpty() ? "" : "  \u00b7  " + round));
        heroVenue.setText(heroFixture.locationLine(this));
        if (heroFixture.isUpcoming()) {
            updateCountdown();
        }
    }

    private void updateCountdown() {
        if (heroFixture == null || !heroFixture.isUpcoming()) {
            return;
        }
        long diffMs = heroFixture.timestampSeconds * 1000L - System.currentTimeMillis();
        if (diffMs <= 0) {
            heroCountdown.setText(R.string.hero_starting_soon);
            return;
        }
        long totalSeconds = diffMs / 1000L;
        long days = totalSeconds / 86400L;
        long hours = (totalSeconds % 86400L) / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        String text;
        if (days > 0) {
            text = String.format(Locale.getDefault(), "%dd %02d:%02d:%02d", days, hours, minutes, seconds);
        } else {
            text = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        }
        heroCountdown.setText(text);
    }

    private List<Fixture> filteredFixtures() {
        List<Fixture> visible = new ArrayList<>();
        for (Fixture fixture : fixtures) {
            if (FILTER_RESULTS.equals(filter)) {
                if (fixture.isUpcoming()) {
                    continue;
                }
            } else if (FILTER_FAVORITES.equals(filter)) {
                if (!FavoriteStore.matchesFixture(favorites, fixture)) {
                    continue;
                }
                if (hideFinished && fixture.isFinished()) {
                    continue;
                }
            } else if (hideFinished && fixture.isFinished()) {
                continue;
            }
            visible.add(fixture);
        }
        Collections.sort(visible, new Comparator<Fixture>() {
            @Override
            public int compare(Fixture left, Fixture right) {
                int time = Long.compare(left.timestampSeconds, right.timestampSeconds);
                if (time == 0) {
                    return Integer.compare(left.number, right.number);
                }
                return time;
            }
        });
        if (FILTER_RESULTS.equals(filter) && newestFirst) {
            Collections.reverse(visible);
        }
        return visible;
    }

    // ── Groups ────────────────────────────────────────────────────────────────

    private void renderGroups() {
        List<GroupTable> tables = buildGroupTables();
        groupAdapter.setItems(tables);
        if (tables.isEmpty()) {
            emptyView.setText(R.string.empty_groups);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }

    private List<GroupTable> buildGroupTables() {
        TreeMap<String, LinkedHashMap<String, TeamStanding>> byGroup = new TreeMap<>();
        for (Fixture fixture : fixtures) {
            if (fixture.group.isEmpty() || !"group".equals(fixture.stage)) {
                continue;
            }
            LinkedHashMap<String, TeamStanding> standings = byGroup.get(fixture.group);
            if (standings == null) {
                standings = new LinkedHashMap<>();
                byGroup.put(fixture.group, standings);
            }
            TeamStanding home = ensureStanding(standings, fixture.homeCode,
                    fixture.homeDisplayName(this));
            TeamStanding away = ensureStanding(standings, fixture.awayCode,
                    fixture.awayDisplayName(this));
            if (fixture.isFinished() && fixture.hasScore()) {
                home.played++;
                away.played++;
                home.goalsFor += fixture.homeGoals;
                home.goalsAgainst += fixture.awayGoals;
                away.goalsFor += fixture.awayGoals;
                away.goalsAgainst += fixture.homeGoals;
                if (fixture.homeGoals > fixture.awayGoals) {
                    home.won++;
                    home.points += 3;
                    away.lost++;
                } else if (fixture.homeGoals < fixture.awayGoals) {
                    away.won++;
                    away.points += 3;
                    home.lost++;
                } else {
                    home.drawn++;
                    away.drawn++;
                    home.points++;
                    away.points++;
                }
            }
        }

        List<GroupTable> tables = new ArrayList<>();
        for (Map.Entry<String, LinkedHashMap<String, TeamStanding>> entry : byGroup.entrySet()) {
            List<TeamStanding> rows = new ArrayList<>(entry.getValue().values());
            Collections.sort(rows, new Comparator<TeamStanding>() {
                @Override
                public int compare(TeamStanding left, TeamStanding right) {
                    if (right.points != left.points) {
                        return Integer.compare(right.points, left.points);
                    }
                    int gdLeft = left.goalsFor - left.goalsAgainst;
                    int gdRight = right.goalsFor - right.goalsAgainst;
                    if (gdRight != gdLeft) {
                        return Integer.compare(gdRight, gdLeft);
                    }
                    if (right.goalsFor != left.goalsFor) {
                        return Integer.compare(right.goalsFor, left.goalsFor);
                    }
                    return left.name.compareToIgnoreCase(right.name);
                }
            });
            tables.add(new GroupTable(TeamNames.groupName(this, entry.getKey()), rows));
        }
        return tables;
    }

    private static TeamStanding ensureStanding(LinkedHashMap<String, TeamStanding> standings,
                                               String code, String name) {
        String key = code == null || code.trim().isEmpty() ? "name:" + name : code.trim();
        TeamStanding standing = standings.get(key);
        if (standing == null) {
            standing = new TeamStanding(name, code == null ? "" : code.trim());
            standings.put(key, standing);
        }
        return standing;
    }

    // ── Bracket ───────────────────────────────────────────────────────────────

    private void renderBracket() {
        bracketContainer.removeAllViews();
        List<Fixture> r16 = bracketMatches("r16");
        List<Fixture> qf = bracketMatches("qf");
        List<Fixture> sf = bracketMatches("sf");
        List<Fixture> finalMatches = bracketMatches("final");
        List<Fixture> third = bracketMatches("third");

        if (r16.isEmpty() && qf.isEmpty() && sf.isEmpty() && finalMatches.isEmpty() && third.isEmpty()) {
            emptyView.setText(R.string.empty_bracket);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        emptyView.setVisibility(View.GONE);

        int step = dp(116);
        addBracketColumn(getString(R.string.round_r16), r16, 1, step);
        addBracketColumn(getString(R.string.round_quarter), qf, 2, step);
        addBracketColumn(getString(R.string.round_semi), sf, 4, step);
        addBracketColumn(getString(R.string.bracket_column_final), finalMatches, 8, step);
        addBracketColumn(getString(R.string.bracket_column_third), third, 8, step);
    }

    private List<Fixture> bracketMatches(String stage) {
        List<Fixture> list = new ArrayList<>();
        for (Fixture fixture : fixtures) {
            if (stage.equals(fixture.stage)) {
                list.add(fixture);
            }
        }
        Collections.sort(list, new Comparator<Fixture>() {
            @Override
            public int compare(Fixture left, Fixture right) {
                return Integer.compare(left.number, right.number);
            }
        });
        return list;
    }

    private void addBracketColumn(String title, List<Fixture> matches, int span, int step) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                dp(196), LinearLayout.LayoutParams.WRAP_CONTENT);
        columnParams.setMarginEnd(dp(8));
        column.setLayoutParams(columnParams);

        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(12);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, 0, 0, dp(8));
        header.setTextColor(MaterialColors.getColor(header, com.google.android.material.R.attr.colorPrimary));
        column.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, (span - 1) * step / 2, 0, 0);
        int gap = Math.max(0, (span - 1) * step);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < matches.size(); i++) {
            if (i > 0 && gap > 0) {
                View spacer = new View(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(1, gap));
                content.addView(spacer);
            }
            final Fixture fixture = matches.get(i);
            View card = inflater.inflate(R.layout.item_bracket_match, content, false);
            bindBracketCard(card, fixture);
            content.addView(card);
        }
        column.addView(content, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        bracketContainer.addView(column);
    }

    private void bindBracketCard(View card, final Fixture fixture) {
        TextView date = card.findViewById(R.id.bracketDate);
        TextView number = card.findViewById(R.id.bracketNumber);
        TextView team1 = card.findViewById(R.id.bracketTeam1);
        TextView team2 = card.findViewById(R.id.bracketTeam2);
        TextView score1 = card.findViewById(R.id.bracketScore1);
        TextView score2 = card.findViewById(R.id.bracketScore2);
        TextView venue = card.findViewById(R.id.bracketVenue);

        date.setText(fixture.dateLineShort(this));
        number.setText(fixture.number > 0 ? getString(R.string.match_number, fixture.number) : "");
        team1.setText(fixture.homeLabel(this));
        team2.setText(fixture.awayLabel(this));
        if (fixture.hasScore()) {
            score1.setText(String.valueOf(fixture.homeGoals));
            score2.setText(String.valueOf(fixture.awayGoals));
        } else {
            score1.setText("");
            score2.setText("");
        }
        String venueText = fixture.locationLine(this);
        if (fixture.hasPenalties()) {
            venueText = venueText + " \u00b7 " + fixture.homePenalties + "\u2013"
                    + fixture.awayPenalties + " " + getString(R.string.penalties_short);
        }
        venue.setText(venueText);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMatchDetail(fixture);
            }
        });
    }

    // ── Dialogs & navigation ──────────────────────────────────────────────────

    private void showFavoritesDialog() {
        FavoritesDialog.show(this, new Runnable() {
            @Override
            public void run() {
                favorites = FavoriteStore.get(MainActivity.this);
                render();
            }
        });
    }

    private void toggleFavorite(TeamStanding team) {
        if (team.code == null || team.code.trim().isEmpty()) {
            return;
        }
        Set<String> current = FavoriteStore.get(this);
        String key = FavoriteStore.key(team.code, team.name);
        boolean removed = current.remove(key);
        if (!removed) {
            current.add(key);
        }
        favorites = current;
        FavoriteStore.save(this, favorites);
        Toast.makeText(this,
                removed ? R.string.toast_favorite_removed : R.string.toast_favorite_added,
                Toast.LENGTH_SHORT).show();
        render();
    }

    private void openMatchDetail(Fixture fixture) {
        startActivity(MatchDetailActivity.createIntent(this, fixture));
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void addToCalendar(Fixture fixture) {
        if (fixture == null || fixture.timestampSeconds <= 0) {
            return;
        }
        long start = fixture.timestampSeconds * 1000L;
        long end = start + 2L * 60L * 60L * 1000L;
        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setData(CalendarContract.Events.CONTENT_URI);
        intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start);
        intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end);
        intent.putExtra(CalendarContract.Events.TITLE,
                getString(R.string.calendar_event_title, fixture.matchTitle(this)));
        intent.putExtra(CalendarContract.Events.EVENT_LOCATION, fixture.locationLine(this));
        intent.putExtra(CalendarContract.Events.DESCRIPTION,
                getString(R.string.calendar_event_description,
                        fixture.roundLabel(this), fixture.locationLine(this), fixture.scoreTitle(this)));
        intent.putExtra(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().getID());
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.toast_no_calendar, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFixture(Fixture fixture) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, fixture.matchTitle(this));
        intent.putExtra(Intent.EXTRA_TEXT, fixture.shareText(this));
        try {
            startActivity(Intent.createChooser(intent, getString(R.string.action_share)));
        } catch (ActivityNotFoundException ignored) {
        }
    }

    // ── Adapters ──────────────────────────────────────────────────────────────

    private final class FixtureAdapter extends RecyclerView.Adapter<FixtureViewHolder> {
        private final List<Fixture> items = new ArrayList<>();

        void setItems(List<Fixture> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public FixtureViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_fixture, parent, false);
            return new FixtureViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FixtureViewHolder holder, int position) {
            holder.bind(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    private final class FixtureViewHolder extends RecyclerView.ViewHolder {
        private final TextView round;
        private final TextView number;
        private final TextView homeTeam;
        private final TextView awayTeam;
        private final TextView scoreChip;
        private final TextView status;
        private final TextView venue;
        private final View goalsSection;
        private final TextView goalsToggle;
        private final View goalsPanel;
        private final LinearLayout goalsHomeColumn;
        private final LinearLayout goalsAwayColumn;
        private final View detailsButton;
        private final View calendarButton;
        private final View shareButton;

        FixtureViewHolder(@NonNull View itemView) {
            super(itemView);
            round = itemView.findViewById(R.id.fixtureRound);
            number = itemView.findViewById(R.id.fixtureNumber);
            homeTeam = itemView.findViewById(R.id.homeTeam);
            awayTeam = itemView.findViewById(R.id.awayTeam);
            scoreChip = itemView.findViewById(R.id.scoreChip);
            status = itemView.findViewById(R.id.fixtureStatus);
            venue = itemView.findViewById(R.id.fixtureVenue);
            goalsSection = itemView.findViewById(R.id.goalsSection);
            goalsToggle = itemView.findViewById(R.id.goalsToggle);
            goalsPanel = itemView.findViewById(R.id.goalsPanel);
            goalsHomeColumn = itemView.findViewById(R.id.goalsHomeColumn);
            goalsAwayColumn = itemView.findViewById(R.id.goalsAwayColumn);
            detailsButton = itemView.findViewById(R.id.detailsButton);
            calendarButton = itemView.findViewById(R.id.calendarButton);
            shareButton = itemView.findViewById(R.id.shareButton);
        }

        void bind(final Fixture fixture) {
            round.setText(fixture.roundLabel(MainActivity.this));
            number.setText(fixture.number > 0 ? getString(R.string.match_number, fixture.number) : "");
            homeTeam.setText(fixture.homeLabel(MainActivity.this));
            awayTeam.setText(fixture.awayLabel(MainActivity.this));

            if (fixture.hasScore()) {
                scoreChip.setText(fixture.scoreText(MainActivity.this));
            } else if (fixture.isLive()) {
                scoreChip.setText(R.string.hero_label_live);
            } else {
                scoreChip.setText(R.string.score_vs);
            }
            scoreChip.setVisibility(View.VISIBLE);

            status.setText(fixture.statusLine(MainActivity.this));
            if (fixture.isLive()) {
                status.setTextColor(MaterialColors.getColor(status,
                        com.google.android.material.R.attr.colorPrimary));
                status.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                status.setTextColor(MaterialColors.getColor(status,
                        com.google.android.material.R.attr.colorOnSurfaceVariant));
                status.setTypeface(Typeface.DEFAULT);
            }
            venue.setText(fixture.locationLine(MainActivity.this));

            boolean hasScorers = !fixture.homeScorers.isEmpty() || !fixture.awayScorers.isEmpty();
            boolean showGoals = fixture.isFinished() && hasScorers;
            if (showGoals) {
                goalsSection.setVisibility(View.VISIBLE);
                populateGoals(goalsHomeColumn, fixture.homeScorers, Gravity.START);
                populateGoals(goalsAwayColumn, fixture.awayScorers, Gravity.END);
                final boolean expanded = expandedGoals.contains(fixture.id);
                goalsPanel.setVisibility(expanded ? View.VISIBLE : View.GONE);
                goalsToggle.setText((expanded ? "\u25b2 " : "\u25bc ") + getString(R.string.action_goals));
                goalsToggle.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean nowExpanded = goalsPanel.getVisibility() == View.VISIBLE;
                        if (nowExpanded) {
                            expandedGoals.remove(fixture.id);
                            goalsPanel.setVisibility(View.GONE);
                            goalsToggle.setText("\u25bc " + getString(R.string.action_goals));
                        } else {
                            expandedGoals.add(fixture.id);
                            goalsPanel.setVisibility(View.VISIBLE);
                            goalsToggle.setText("\u25b2 " + getString(R.string.action_goals));
                        }
                    }
                });
            } else {
                goalsSection.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openMatchDetail(fixture);
                }
            });
            detailsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openMatchDetail(fixture);
                }
            });
            calendarButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addToCalendar(fixture);
                }
            });
            shareButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    shareFixture(fixture);
                }
            });
        }

        private void populateGoals(LinearLayout column, List<GoalEvent> goals, int gravity) {
            column.removeAllViews();
            if (goals.isEmpty()) {
                TextView dash = new TextView(MainActivity.this);
                dash.setText("\u2014");
                dash.setTextSize(12);
                dash.setGravity(gravity);
                dash.setTextColor(MaterialColors.getColor(dash,
                        com.google.android.material.R.attr.colorOnSurfaceVariant));
                column.addView(dash);
                return;
            }
            for (GoalEvent goal : goals) {
                TextView line = new TextView(MainActivity.this);
                line.setText(goal.label(MainActivity.this));
                line.setTextSize(12);
                line.setGravity(gravity);
                line.setTextColor(MaterialColors.getColor(line,
                        com.google.android.material.R.attr.colorOnSurface));
                column.addView(line);
            }
        }
    }

    private final class GroupAdapter extends RecyclerView.Adapter<GroupViewHolder> {
        private final List<GroupTable> items = new ArrayList<>();

        void setItems(List<GroupTable> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_group, parent, false);
            return new GroupViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
            holder.bind(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    private final class GroupViewHolder extends RecyclerView.ViewHolder {
        private final TextView groupName;
        private final LinearLayout groupRows;

        GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            groupName = itemView.findViewById(R.id.groupName);
            groupRows = itemView.findViewById(R.id.groupRows);
        }

        void bind(GroupTable table) {
            groupName.setText(table.name);
            groupRows.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(MainActivity.this);
            int rank = 1;
            for (TeamStanding team : table.rows) {
                View row = inflater.inflate(R.layout.item_standings_row, groupRows, false);
                TextView rankView = row.findViewById(R.id.standingRank);
                TextView teamView = row.findViewById(R.id.standingTeam);
                TextView mpView = row.findViewById(R.id.standingMp);
                TextView wView = row.findViewById(R.id.standingW);
                TextView dView = row.findViewById(R.id.standingD);
                TextView lView = row.findViewById(R.id.standingL);
                TextView gdView = row.findViewById(R.id.standingGd);
                TextView ptsView = row.findViewById(R.id.standingPts);
                View bar = row.findViewById(R.id.standingBar);

                rankView.setText(String.valueOf(rank));
                boolean canFavorite = team.code != null && !team.code.trim().isEmpty();
                final boolean isFavorite = FavoriteStore.isTeamFavorite(favorites, team.code, team.name);
                String star = canFavorite ? (isFavorite ? "\u2605 " : "\u2606 ") : "";
                String flag = FlagEmoji.forCode(team.code);
                String label = star + (flag.isEmpty() ? team.name : flag + "  " + team.name);
                teamView.setText(label);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (canFavorite) {
                            toggleFavorite(team);
                        }
                    }
                });
                teamView.setTypeface(rank <= 2 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                mpView.setText(String.valueOf(team.played));
                wView.setText(String.valueOf(team.won));
                dView.setText(String.valueOf(team.drawn));
                lView.setText(String.valueOf(team.lost));
                int gd = team.goalsFor - team.goalsAgainst;
                gdView.setText((gd > 0 ? "+" : "") + gd);
                ptsView.setText(String.valueOf(team.points));
                bar.setVisibility(rank <= 2 ? View.VISIBLE : View.INVISIBLE);
                groupRows.addView(row);
                rank++;
            }
        }
    }

    // ── Small data holders ────────────────────────────────────────────────────

    private static final class GroupTable {
        final String name;
        final List<TeamStanding> rows;

        GroupTable(String name, List<TeamStanding> rows) {
            this.name = name;
            this.rows = rows;
        }
    }

    private static final class TeamStanding {
        final String name;
        final String code;
        int played;
        int won;
        int drawn;
        int lost;
        int goalsFor;
        int goalsAgainst;
        int points;

        TeamStanding(String name, String code) {
            this.name = name;
            this.code = code;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
