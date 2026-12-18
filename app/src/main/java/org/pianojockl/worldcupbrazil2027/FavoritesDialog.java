package org.pianojockl.worldcupbrazil2027;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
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
        final View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_favorites, null);
        final ScrollView scroll = dialogView.findViewById(R.id.favoritesScroll);
        int maxHeight = (int) Math.min(dp(activity, 360), activity.getResources().getDisplayMetrics().heightPixels * 0.5f);
        ViewGroup.LayoutParams scrollParams = scroll.getLayoutParams();
        scrollParams.height = maxHeight;
        scroll.setLayoutParams(scrollParams);

        final LinearLayout list = dialogView.findViewById(R.id.favoritesList);
        final List<MaterialCheckBox> boxes = new ArrayList<>();
        for (Team team : teams) {
            MaterialCheckBox box = new MaterialCheckBox(activity);
            String flag = FlagEmoji.forCode(team.code);
            StringBuilder label = new StringBuilder();
            if (!flag.isEmpty()) {
                label.append(flag).append("  ");
            }
            label.append(TeamNames.display(activity, team.code, team.name, ""));
            if (!team.group.isEmpty()) {
                label.append("  \u00b7  ").append(TeamNames.groupName(activity, team.group));
            }
            box.setText(label.toString());
            box.setChecked(FavoriteStore.isTeamFavorite(favorites, team.code, team.name));
            list.addView(box, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            boxes.add(box);
        }

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.favorites_dialog_title)
                .setView(dialogView)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Set<String> updated = new HashSet<>();
                        for (int i = 0; i < teams.size(); i++) {
                            if (boxes.get(i).isChecked()) {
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

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
