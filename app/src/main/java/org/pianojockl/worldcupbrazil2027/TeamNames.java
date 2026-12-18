package org.pianojockl.worldcupbrazil2027;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * Localized display names for teams and groups. Country names fall back to the
 * data's English name when no localized translation is available.
 */
final class TeamNames {
    private static final Map<String, String> GERMAN_NAMES = new HashMap<>();

    static {
        GERMAN_NAMES.put("BRA", "Brasilien");
        GERMAN_NAMES.put("NZL", "Neuseeland");
        GERMAN_NAMES.put("PRK", "Nordkorea");
        GERMAN_NAMES.put("AUT", "Österreich");
        GERMAN_NAMES.put("SLV", "El Salvador");
        GERMAN_NAMES.put("ENG", "England");
        GERMAN_NAMES.put("MAR", "Marokko");
        GERMAN_NAMES.put("COL", "Kolumbien");
        GERMAN_NAMES.put("DEN", "Dänemark");
        GERMAN_NAMES.put("ESP", "Spanien");
        GERMAN_NAMES.put("AUS", "Australien");
        GERMAN_NAMES.put("MWI", "Malawi");
        GERMAN_NAMES.put("ARG", "Argentinien");
        GERMAN_NAMES.put("CAN", "Kanada");
        GERMAN_NAMES.put("CHN", "China");
        GERMAN_NAMES.put("ITA", "Italien");
        GERMAN_NAMES.put("VEN", "Venezuela");
        GERMAN_NAMES.put("RSA", "Südafrika");
        GERMAN_NAMES.put("GER", "Deutschland");
        GERMAN_NAMES.put("HAI", "Haiti");
        GERMAN_NAMES.put("GHA", "Ghana");
        GERMAN_NAMES.put("KOR", "Südkorea");
        GERMAN_NAMES.put("NOR", "Norwegen");
        GERMAN_NAMES.put("FRA", "Frankreich");
        GERMAN_NAMES.put("ISL", "Island");
        GERMAN_NAMES.put("CMR", "Kamerun");
        GERMAN_NAMES.put("JAM", "Jamaika");
        GERMAN_NAMES.put("JPN", "Japan");
        GERMAN_NAMES.put("MEX", "Mexiko");
        GERMAN_NAMES.put("NED", "Niederlande");
        GERMAN_NAMES.put("ALG", "Algerien");
        GERMAN_NAMES.put("USA", "USA");
        GERMAN_NAMES.put("PHI", "Philippinen");
        GERMAN_NAMES.put("IRL", "Irland");
        GERMAN_NAMES.put("SWE", "Schweden");
    }

    private TeamNames() {
    }

    static String display(Context context, String code, String fallbackName, String placeholderKey) {
        String cleanCode = code == null ? "" : code.trim().toUpperCase();
        if (!cleanCode.isEmpty()) {
            if (isGerman(context)) {
                String localized = GERMAN_NAMES.get(cleanCode);
                if (localized != null) {
                    return localized;
                }
            }
            if (fallbackName != null && !fallbackName.trim().isEmpty()) {
                return fallbackName.trim();
            }
            return cleanCode;
        }
        return PlaceholderText.format(context, placeholderKey, fallbackName);
    }

    static String groupLabel(Context context, String letter) {
        if (letter == null || letter.trim().isEmpty()) {
            return "";
        }
        return context.getString(R.string.group_label, letter.trim());
    }

    static String groupName(Context context, String rawGroup) {
        if (rawGroup == null || rawGroup.trim().isEmpty()) {
            return "";
        }
        String trimmed = rawGroup.trim();
        if (trimmed.startsWith("Group ")) {
            return groupLabel(context, trimmed.substring("Group ".length()).trim());
        }
        if (trimmed.length() == 1) {
            return groupLabel(context, trimmed);
        }
        return trimmed;
    }

    private static boolean isGerman(Context context) {
        if ("de".equals(context.getResources().getConfiguration().locale.getLanguage())) {
            return true;
        }
        return false;
    }
}
