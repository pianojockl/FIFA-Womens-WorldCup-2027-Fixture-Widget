package org.pianojockl.worldcupbrazil2027;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Persistent user preferences for language, theme and fixture visibility.
 */
final class AppPreferences {
    static final String THEME_SYSTEM = "system";
    static final String THEME_LIGHT = "light";
    static final String THEME_DARK = "dark";

    static final String LANGUAGE_SYSTEM = "system";
    static final String LANGUAGE_GERMAN = "de";
    static final String LANGUAGE_ENGLISH = "en";

    private static final String PREFS = "worldcup_preferences";
    private static final String KEY_THEME = "theme";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_HIDE_FINISHED = "hide_finished";

    private AppPreferences() {
    }

    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String getTheme(Context context) {
        String value = prefs(context).getString(KEY_THEME, THEME_SYSTEM);
        if (THEME_LIGHT.equals(value) || THEME_DARK.equals(value)) {
            return value;
        }
        return THEME_SYSTEM;
    }

    static void setTheme(Context context, String value) {
        prefs(context).edit().putString(KEY_THEME, value).apply();
        applyTheme(context);
    }

    static void applyTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(nightModeFor(getTheme(context)));
    }

    static int nightModeFor(String theme) {
        if (THEME_LIGHT.equals(theme)) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        }
        if (THEME_DARK.equals(theme)) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    static String getLanguage(Context context) {
        String value = prefs(context).getString(KEY_LANGUAGE, LANGUAGE_SYSTEM);
        if (LANGUAGE_GERMAN.equals(value) || LANGUAGE_ENGLISH.equals(value)) {
            return value;
        }
        return LANGUAGE_SYSTEM;
    }

    static void setLanguage(Context context, String value) {
        prefs(context).edit().putString(KEY_LANGUAGE, value).apply();
        applyLanguage(value);
    }

    static void applyLanguage(String language) {
        LocaleListCompat locales;
        if (LANGUAGE_GERMAN.equals(language)) {
            locales = LocaleListCompat.forLanguageTags("de");
        } else if (LANGUAGE_ENGLISH.equals(language)) {
            locales = LocaleListCompat.forLanguageTags("en");
        } else {
            locales = LocaleListCompat.getEmptyLocaleList();
        }
        AppCompatDelegate.setApplicationLocales(locales);
    }

    static void applyAll(Context context) {
        applyTheme(context);
        applyLanguage(getLanguage(context));
    }

    static boolean isHideFinished(Context context) {
        return prefs(context).getBoolean(KEY_HIDE_FINISHED, true);
    }

    static void setHideFinished(Context context, boolean hide) {
        prefs(context).edit().putBoolean(KEY_HIDE_FINISHED, hide).apply();
    }
}
