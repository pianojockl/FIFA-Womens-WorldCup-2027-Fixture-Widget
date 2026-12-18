package org.pianojockl.worldcupbrazil2027;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps FIFA three-letter country codes to Unicode flag emoji strings.
 */
final class FlagEmoji {
    private static final Map<String, String> ISO2_BY_CODE = new HashMap<>();

    static {
        // 2027 Women's World Cup teams and play-off contenders
        ISO2_BY_CODE.put("BRA", "BR");
        ISO2_BY_CODE.put("NZL", "NZ");
        ISO2_BY_CODE.put("PRK", "KP");
        ISO2_BY_CODE.put("AUT", "AT");
        ISO2_BY_CODE.put("SLV", "SV");
        ISO2_BY_CODE.put("ENG", "ENG");
        ISO2_BY_CODE.put("MAR", "MA");
        ISO2_BY_CODE.put("COL", "CO");
        ISO2_BY_CODE.put("DEN", "DK");
        ISO2_BY_CODE.put("ESP", "ES");
        ISO2_BY_CODE.put("AUS", "AU");
        ISO2_BY_CODE.put("MWI", "MW");
        ISO2_BY_CODE.put("ARG", "AR");
        ISO2_BY_CODE.put("CAN", "CA");
        ISO2_BY_CODE.put("CHN", "CN");
        ISO2_BY_CODE.put("ITA", "IT");
        ISO2_BY_CODE.put("VEN", "VE");
        ISO2_BY_CODE.put("RSA", "ZA");
        ISO2_BY_CODE.put("GER", "DE");
        ISO2_BY_CODE.put("HAI", "HT");
        ISO2_BY_CODE.put("GHA", "GH");
        ISO2_BY_CODE.put("KOR", "KR");
        ISO2_BY_CODE.put("NOR", "NO");
        ISO2_BY_CODE.put("FRA", "FR");
        ISO2_BY_CODE.put("ISL", "IS");
        ISO2_BY_CODE.put("CMR", "CM");
        ISO2_BY_CODE.put("JAM", "JM");
        ISO2_BY_CODE.put("JPN", "JP");
        ISO2_BY_CODE.put("MEX", "MX");
        ISO2_BY_CODE.put("NED", "NL");
        ISO2_BY_CODE.put("ALG", "DZ");
        ISO2_BY_CODE.put("USA", "US");
        ISO2_BY_CODE.put("PHI", "PH");
        ISO2_BY_CODE.put("IRL", "IE");
        ISO2_BY_CODE.put("SWE", "SE");

        // Other common international teams
        ISO2_BY_CODE.put("SUI", "CH");
        ISO2_BY_CODE.put("SCO", "SCO");
        ISO2_BY_CODE.put("WAL", "WAL");
        ISO2_BY_CODE.put("CZE", "CZ");
        ISO2_BY_CODE.put("SRB", "RS");
        ISO2_BY_CODE.put("POL", "PL");
        ISO2_BY_CODE.put("POR", "PT");
        ISO2_BY_CODE.put("BEL", "BE");
        ISO2_BY_CODE.put("CRO", "HR");
        ISO2_BY_CODE.put("UKR", "UA");
        ISO2_BY_CODE.put("FIN", "FI");
        ISO2_BY_CODE.put("RUS", "RU");
        ISO2_BY_CODE.put("TUR", "TR");
        ISO2_BY_CODE.put("GRE", "GR");
        ISO2_BY_CODE.put("ROU", "RO");
        ISO2_BY_CODE.put("HUN", "HU");
        ISO2_BY_CODE.put("SVK", "SK");
        ISO2_BY_CODE.put("SVN", "SI");
        ISO2_BY_CODE.put("BIH", "BA");
        ISO2_BY_CODE.put("ALB", "AL");
        ISO2_BY_CODE.put("MKD", "MK");
        ISO2_BY_CODE.put("MNE", "ME");
        ISO2_BY_CODE.put("KOS", "XK");
        ISO2_BY_CODE.put("GEO", "GE");
        ISO2_BY_CODE.put("ISR", "IL");
        ISO2_BY_CODE.put("IRN", "IR");
        ISO2_BY_CODE.put("IRQ", "IQ");
        ISO2_BY_CODE.put("JOR", "JO");
        ISO2_BY_CODE.put("KSA", "SA");
        ISO2_BY_CODE.put("QAT", "QA");
        ISO2_BY_CODE.put("UAE", "AE");
        ISO2_BY_CODE.put("UZB", "UZ");
        ISO2_BY_CODE.put("THA", "TH");
        ISO2_BY_CODE.put("VIE", "VN");
        ISO2_BY_CODE.put("MYA", "MM");
        ISO2_BY_CODE.put("IND", "IN");
        ISO2_BY_CODE.put("NEP", "NP");
        ISO2_BY_CODE.put("BAN", "BD");
        ISO2_BY_CODE.put("SRI", "LK");
        ISO2_BY_CODE.put("IDN", "ID");
        ISO2_BY_CODE.put("MAS", "MY");
        ISO2_BY_CODE.put("SIN", "SG");
        ISO2_BY_CODE.put("HKG", "HK");
        ISO2_BY_CODE.put("TPE", "TW");
        ISO2_BY_CODE.put("KGZ", "KG");
        ISO2_BY_CODE.put("TJK", "TJ");
        ISO2_BY_CODE.put("TKM", "TM");
        ISO2_BY_CODE.put("KAZ", "KZ");
        ISO2_BY_CODE.put("AFG", "AF");
        ISO2_BY_CODE.put("PAK", "PK");
        ISO2_BY_CODE.put("URU", "UY");
        ISO2_BY_CODE.put("PAR", "PY");
        ISO2_BY_CODE.put("CHI", "CL");
        ISO2_BY_CODE.put("PER", "PE");
        ISO2_BY_CODE.put("ECU", "EC");
        ISO2_BY_CODE.put("BOL", "BO");
        ISO2_BY_CODE.put("CRC", "CR");
        ISO2_BY_CODE.put("PAN", "PA");
        ISO2_BY_CODE.put("GUA", "GT");
        ISO2_BY_CODE.put("HON", "HN");
        ISO2_BY_CODE.put("NCA", "NI");
        ISO2_BY_CODE.put("DOM", "DO");
        ISO2_BY_CODE.put("PUR", "PR");
        ISO2_BY_CODE.put("TRI", "TT");
        ISO2_BY_CODE.put("CUB", "CU");
        ISO2_BY_CODE.put("NGA", "NG");
        ISO2_BY_CODE.put("ZAM", "ZM");
        ISO2_BY_CODE.put("TUN", "TN");
        ISO2_BY_CODE.put("EGY", "EG");
        ISO2_BY_CODE.put("CIV", "CI");
        ISO2_BY_CODE.put("COD", "CD");
        ISO2_BY_CODE.put("CGO", "CG");
        ISO2_BY_CODE.put("SEN", "SN");
        ISO2_BY_CODE.put("UGA", "UG");
        ISO2_BY_CODE.put("TAN", "TZ");
        ISO2_BY_CODE.put("KEN", "KE");
        ISO2_BY_CODE.put("ETH", "ET");
        ISO2_BY_CODE.put("MOZ", "MZ");
        ISO2_BY_CODE.put("BOT", "BW");
        ISO2_BY_CODE.put("ZIM", "ZW");
        ISO2_BY_CODE.put("BEN", "BJ");
        ISO2_BY_CODE.put("TOG", "TG");
        ISO2_BY_CODE.put("MLI", "ML");
        ISO2_BY_CODE.put("BFA", "BF");
        ISO2_BY_CODE.put("NIG", "NE");
        ISO2_BY_CODE.put("GAB", "GA");
        ISO2_BY_CODE.put("EQG", "GQ");
        ISO2_BY_CODE.put("ANG", "AO");
        ISO2_BY_CODE.put("NAM", "NA");
        ISO2_BY_CODE.put("FIJ", "FJ");
        ISO2_BY_CODE.put("PNG", "PG");
        ISO2_BY_CODE.put("TAH", "PF");
        ISO2_BY_CODE.put("SOL", "SB");
        ISO2_BY_CODE.put("SAM", "WS");
        ISO2_BY_CODE.put("TGA", "TO");
        ISO2_BY_CODE.put("VAN", "VU");
        ISO2_BY_CODE.put("NCL", "NC");
        ISO2_BY_CODE.put("COK", "CK");
        ISO2_BY_CODE.put("LUX", "LU");
        ISO2_BY_CODE.put("LVA", "LV");
        ISO2_BY_CODE.put("LTU", "LT");
        ISO2_BY_CODE.put("EST", "EE");
        ISO2_BY_CODE.put("BLR", "BY");
        ISO2_BY_CODE.put("MDA", "MD");
        ISO2_BY_CODE.put("ARM", "AM");
        ISO2_BY_CODE.put("AZE", "AZ");
        ISO2_BY_CODE.put("CYP", "CY");
        ISO2_BY_CODE.put("MLT", "MT");
        ISO2_BY_CODE.put("FRO", "FO");
        ISO2_BY_CODE.put("AND", "AD");
        ISO2_BY_CODE.put("SMR", "SM");
        ISO2_BY_CODE.put("LIE", "LI");
        ISO2_BY_CODE.put("GIB", "GI");
        ISO2_BY_CODE.put("CUW", "CW");
    }

    static String forCode(String fifaCode) {
        if (fifaCode == null) {
            return "";
        }
        String code = fifaCode.trim().toUpperCase();
        if (code.isEmpty()) {
            return "";
        }
        String iso2 = ISO2_BY_CODE.get(code);
        if (iso2 == null) {
            return "";
        }
        if ("ENG".equals(iso2)) {
            return subdivisionFlag("\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67");
        }
        if ("SCO".equals(iso2)) {
            return subdivisionFlag("\uDB40\uDC67\uDB40\uDC62\uDB40\uDC73\uDB40\uDC63\uDB40\uDC74");
        }
        if ("WAL".equals(iso2)) {
            return subdivisionFlag("\uDB40\uDC67\uDB40\uDC62\uDB40\uDC77\uDB40\uDC6C\uDB40\uDC73");
        }
        return regionalFlag(iso2);
    }

    /**
     * Builds a two-letter Regional Indicator flag emoji from an ISO 3166-1 alpha-2 code.
     */
    private static String regionalFlag(String iso2) {
        if (iso2 == null || iso2.length() != 2) {
            return "";
        }
        String a = new String(Character.toChars(0x1F1E6 + (Character.toUpperCase(iso2.charAt(0)) - 'A')));
        String b = new String(Character.toChars(0x1F1E6 + (Character.toUpperCase(iso2.charAt(1)) - 'A')));
        return a + b;
    }

    private static String subdivisionFlag(String encodedTag) {
        return "\uD83C\uDFF4" + encodedTag + "\uDB40\uDC7F";
    }

    private FlagEmoji() {
    }
}
