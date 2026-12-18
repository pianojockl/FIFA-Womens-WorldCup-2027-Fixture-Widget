package org.pianojockl.worldcupbrazil2027;

import android.app.Activity;
import android.content.DialogInterface;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class FavoritesDialog {
    private FavoritesDialog() {
    }

    static void show(final Activity activity, final Runnable onSaved) {
        final List<Team> teams = new FixtureRepository(activity).cachedTeams();
        if (teams.isEmpty()) {
            Toast.makeText(activity, R.string.empty_favorites, Toast.LENGTH_SHORT).show();
            return;
        }
        final Set<String> favorites = FavoriteStore.get(activity);
        final String[] labels = new String[teams.size()];
        final boolean[] checked = new boolean[teams.size()];
        for (int i = 0; i < teams.size(); i++) {
            Team team = teams.get(i);
            String flag = FlagEmoji.forCode(team.code);
            StringBuilder label = new StringBuilder();
            if (!flag.isEmpty()) {
                label.append(flag).append("  ");
            }
            label.append(TeamNames.display(activity, team.code, team.name, ""));
            if (!team.group.isEmpty()) {
                label.append("  \u00b7  ").append(TeamNames.groupName(activity, team.group));
            }
            labels[i] = label.toString();
            checked[i] = FavoriteStore.isTeamFavorite(favorites, team.code, team.name);
        }

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.favorites_dialog_title)
                .setMessage(R.string.favorites_dialog_hint)
                .setMultiChoiceItems(labels, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                        checked[which] = isChecked;
                    }
                })
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Set<String> updated = new HashSet<>();
                        for (int i = 0; i < teams.size(); i++) {
                            if (checked[i]) {
                                Team team = teams.get(i);
                                updated.add(FavoriteStore.key(team.code, team.name));
                            }
                        }
                        FavoriteStore.save(activity, updated);
                        if (onSaved != null) {
                            onSaved.run();
                        }
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
