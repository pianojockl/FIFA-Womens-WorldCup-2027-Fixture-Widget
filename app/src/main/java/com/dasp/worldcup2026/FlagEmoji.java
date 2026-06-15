package com.dasp.worldcup2026;

/**
 * Maps team names used in the 2026 World Cup fixture data to Unicode flag emoji strings.
 * Standard national flags use pairs of Regional Indicator Symbol Letters (U+1F1E6–U+1F1FF).
 * Subdivision flags (England, Scotland) use emoji tag sequences.
 */
final class FlagEmoji {

    /** Returns the flag emoji for the given team name, or an empty string if unknown. */
    static String forTeam(String name) {
        if (name == null) return "";
        switch (name.trim()) {
            case "Algeria":             return flag("DZ");
            case "Argentina":           return flag("AR");
            case "Australia":           return flag("AU");
            case "Austria":             return flag("AT");
            case "Belgium":             return flag("BE");
            case "Bosnia & Herzegovina": return flag("BA");
            case "Brazil":              return flag("BR");
            case "Canada":              return flag("CA");
            case "Cape Verde":          return flag("CV");
            case "Colombia":            return flag("CO");
            case "Croatia":             return flag("HR");
            case "Cura\u00e7ao":        return flag("CW");
            case "Czech Republic":      return flag("CZ");
            case "DR Congo":            return flag("CD");
            case "Ecuador":             return flag("EC");
            case "Egypt":               return flag("EG");
            // England: 🏴󠁧󠁢󠁥󠁮󠁧󁿢  (gbeng tag sequence)
            case "England":
                return "\uD83C\uDFF4"
                        + "\uDB40\uDC67\uDB40\uDC62"
                        + "\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67"
                        + "\uDB40\uDC7F";
            case "France":              return flag("FR");
            case "Germany":             return flag("DE");
            case "Ghana":               return flag("GH");
            case "Haiti":               return flag("HT");
            case "Iran":                return flag("IR");
            case "Iraq":                return flag("IQ");
            case "Ivory Coast":         return flag("CI");
            case "Japan":               return flag("JP");
            case "Jordan":              return flag("JO");
            case "Mexico":              return flag("MX");
            case "Morocco":             return flag("MA");
            case "Netherlands":         return flag("NL");
            case "New Zealand":         return flag("NZ");
            case "Norway":              return flag("NO");
            case "Panama":              return flag("PA");
            case "Paraguay":            return flag("PY");
            case "Portugal":            return flag("PT");
            case "Qatar":               return flag("QA");
            case "Saudi Arabia":        return flag("SA");
            // Scotland: 🏴󠁧󠁢󠁳󠁣󠁴󁿢  (gbsct tag sequence)
            case "Scotland":
                return "\uD83C\uDFF4"
                        + "\uDB40\uDC67\uDB40\uDC62"
                        + "\uDB40\uDC73\uDB40\uDC63\uDB40\uDC74"
                        + "\uDB40\uDC7F";
            case "Senegal":             return flag("SN");
            case "South Africa":        return flag("ZA");
            case "South Korea":         return flag("KR");
            case "Spain":               return flag("ES");
            case "Sweden":              return flag("SE");
            case "Switzerland":         return flag("CH");
            case "Tunisia":             return flag("TN");
            case "Turkey":              return flag("TR");
            case "USA":                 return flag("US");
            case "Uruguay":             return flag("UY");
            case "Uzbekistan":          return flag("UZ");
            default:                    return "";
        }
    }

    /**
     * Builds a two-letter Regional Indicator flag emoji from an ISO 3166-1 alpha-2 code.
     * e.g. "DE" → 🇩🇪
     */
    private static String flag(String iso2) {
        if (iso2 == null || iso2.length() != 2) return "";
        String a = new String(Character.toChars(0x1F1E6 + (Character.toUpperCase(iso2.charAt(0)) - 'A')));
        String b = new String(Character.toChars(0x1F1E6 + (Character.toUpperCase(iso2.charAt(1)) - 'A')));
        return a + b;
    }

    private FlagEmoji() {}
}
