package org.pianojockl.worldcupbrazil2027;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.checkbox.MaterialCheckBox;

public final class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        EdgeToEdge.apply(this, findViewById(R.id.root), findViewById(R.id.appBar));

        setupLanguage();
        setupTheme();
        setupHideFinished();
        setupFavorites();
    }

    private void setupLanguage() {
        RadioGroup group = findViewById(R.id.languageGroup);
        String language = AppPreferences.getLanguage(this);
        if (AppPreferences.LANGUAGE_GERMAN.equals(language)) {
            group.check(R.id.languageGerman);
        } else if (AppPreferences.LANGUAGE_ENGLISH.equals(language)) {
            group.check(R.id.languageEnglish);
        } else {
            group.check(R.id.languageSystem);
        }
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                String value;
                if (checkedId == R.id.languageGerman) {
                    value = AppPreferences.LANGUAGE_GERMAN;
                } else if (checkedId == R.id.languageEnglish) {
                    value = AppPreferences.LANGUAGE_ENGLISH;
                } else {
                    value = AppPreferences.LANGUAGE_SYSTEM;
                }
                if (!value.equals(AppPreferences.getLanguage(SettingsActivity.this))) {
                    AppPreferences.setLanguage(SettingsActivity.this, value);
                }
            }
        });
    }

    private void setupTheme() {
        RadioGroup group = findViewById(R.id.themeGroup);
        String theme = AppPreferences.getTheme(this);
        if (AppPreferences.THEME_LIGHT.equals(theme)) {
            group.check(R.id.themeLight);
        } else if (AppPreferences.THEME_DARK.equals(theme)) {
            group.check(R.id.themeDark);
        } else {
            group.check(R.id.themeSystem);
        }
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                String value;
                if (checkedId == R.id.themeLight) {
                    value = AppPreferences.THEME_LIGHT;
                } else if (checkedId == R.id.themeDark) {
                    value = AppPreferences.THEME_DARK;
                } else {
                    value = AppPreferences.THEME_SYSTEM;
                }
                if (!value.equals(AppPreferences.getTheme(SettingsActivity.this))) {
                    AppPreferences.setTheme(SettingsActivity.this, value);
                }
            }
        });
    }

    private void setupHideFinished() {
        MaterialCheckBox checkbox = findViewById(R.id.hideFinishedDefaultCheckbox);
        checkbox.setChecked(AppPreferences.isHideFinished(this));
        checkbox.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                AppPreferences.setHideFinished(SettingsActivity.this, isChecked);
            }
        });
    }

    private void setupFavorites() {
        View button = findViewById(R.id.manageFavoritesButton);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FavoritesDialog.show(SettingsActivity.this, null);
            }
        });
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
