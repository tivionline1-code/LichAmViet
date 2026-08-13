package com.felix.lichamviet;

public final class SolarTermUtils {
    private SolarTermUtils() {}
    private static final String[] TERMS = {
            "Xuân phân","Thanh minh","Cốc vũ","Lập hạ","Tiểu mãn","Mang chủng",
            "Hạ chí","Tiểu thử","Đại thử","Lập thu","Xử thử","Bạch lộ",
            "Thu phân","Hàn lộ","Sương giáng","Lập đông","Tiểu tuyết","Đại tuyết",
            "Đông chí","Tiểu hàn","Đại hàn","Lập xuân","Vũ thủy","Kinh trập"
    };

    // Approximate apparent solar longitude; accurate enough for daily solar-term labeling.
    public static String currentTerm(int day, int month, int year) {
        int jd = LunarCalendar.jdFromDate(day, month, year);
        double lon = sunLongitudeDegrees(jd - 0.5 - 7.0 / 24.0);
        int idx = (int)Math.floor(normalize(lon) / 15.0);
        return TERMS[idx % 24];
    }

    public static String termWithProgress(int day, int month, int year) {
        int jd = LunarCalendar.jdFromDate(day, month, year);
        double lon = normalize(sunLongitudeDegrees(jd - 0.5 - 7.0 / 24.0));
        int idx = (int)Math.floor(lon / 15.0);
        double pct = (lon - idx * 15.0) / 15.0 * 100.0;
        return TERMS[idx % 24] + " • " + Math.round(pct) + "%";
    }

    private static double sunLongitudeDegrees(double jdn) {
        double T = (jdn - 2451545.0) / 36525.0;
        double T2 = T * T;
        double M = Math.toRadians(357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2);
        double L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2;
        double dl = (1.914600 - 0.004817 * T - 0.000014 * T2) * Math.sin(M)
                + (0.019993 - 0.000101 * T) * Math.sin(2 * M)
                + 0.000290 * Math.sin(3 * M);
        return normalize(L0 + dl);
    }

    private static double normalize(double deg) {
        deg %= 360.0;
        return deg < 0 ? deg + 360.0 : deg;
    }
}
