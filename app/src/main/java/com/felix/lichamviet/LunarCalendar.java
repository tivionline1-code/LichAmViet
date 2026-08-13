package com.felix.lichamviet;

public final class LunarCalendar {
    private LunarCalendar() {}
    private static final double PI = Math.PI;

    private static int INT(double d) { return (int)Math.floor(d); }

    public static int jdFromDate(int dd, int mm, int yy) {
        int a = INT((14 - mm) / 12.0);
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + INT((153 * m + 2) / 5.0) + 365 * y + INT(y / 4.0)
                - INT(y / 100.0) + INT(y / 400.0) - 32045;
        if (jd < 2299161) {
            jd = dd + INT((153 * m + 2) / 5.0) + 365 * y + INT(y / 4.0) - 32083;
        }
        return jd;
    }

    public static int getNewMoonDay(int k, double timeZone) {
        double T = k / 1236.85;
        double T2 = T * T;
        double T3 = T2 * T;
        double dr = PI / 180.0;
        double jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * T2 - 0.000000155 * T3;
        jd1 += 0.00033 * Math.sin((166.56 + 132.87 * T - 0.009173 * T2) * dr);
        double M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3;
        double Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3;
        double F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3;
        double c1 = (0.1734 - 0.000393 * T) * Math.sin(M * dr)
                + 0.0021 * Math.sin(2 * dr * M)
                - 0.4068 * Math.sin(Mpr * dr)
                + 0.0161 * Math.sin(2 * dr * Mpr)
                - 0.0004 * Math.sin(3 * dr * Mpr)
                + 0.0104 * Math.sin(2 * dr * F)
                - 0.0051 * Math.sin((M + Mpr) * dr)
                - 0.0074 * Math.sin((M - Mpr) * dr)
                + 0.0004 * Math.sin((2 * F + M) * dr)
                - 0.0004 * Math.sin((2 * F - M) * dr)
                - 0.0006 * Math.sin((2 * F + Mpr) * dr)
                + 0.0010 * Math.sin((2 * F - Mpr) * dr)
                + 0.0005 * Math.sin((2 * Mpr + M) * dr);
        double deltaT;
        if (T < -11) {
            deltaT = 0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3;
        } else {
            deltaT = -0.000278 + 0.000265 * T + 0.000262 * T2;
        }
        double jdNew = jd1 + c1 - deltaT;
        return INT(jdNew + 0.5 + timeZone / 24.0);
    }

    public static int getSunLongitude(int jdn, double timeZone) {
        double T = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0;
        double T2 = T * T;
        double dr = PI / 180.0;
        double M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2;
        double L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2;
        double dl = (1.914600 - 0.004817 * T - 0.000014 * T2) * Math.sin(dr * M);
        dl += (0.019993 - 0.000101 * T) * Math.sin(dr * 2 * M) + 0.000290 * Math.sin(dr * 3 * M);
        double L = (L0 + dl) * dr;
        L -= PI * 2 * INT(L / (PI * 2));
        return INT(L / PI * 6);
    }

    public static int getLunarMonth11(int yy, double timeZone) {
        double off = jdFromDate(31, 12, yy) - 2415021.076998695;
        int k = INT(off / 29.530588853);
        int nm = getNewMoonDay(k, timeZone);
        int sunLong = getSunLongitude(nm, timeZone);
        if (sunLong >= 9) nm = getNewMoonDay(k - 1, timeZone);
        return nm;
    }

    public static int getLeapMonthOffset(int a11, double timeZone) {
        int k = INT(0.5 + (a11 - 2415021.076998695) / 29.530588853);
        int last = 0;
        int i = 1;
        int arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        do {
            last = arc;
            i++;
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        } while (arc != last && i < 14);
        return i - 1;
    }

    // Returns {lunarDay, lunarMonth, lunarYear, leap(0/1)} for Vietnam timezone UTC+7.
    public static int[] solarToLunar(int dd, int mm, int yy) {
        return solarToLunar(dd, mm, yy, 7.0);
    }

    public static int[] solarToLunar(int dd, int mm, int yy, double timeZone) {
        int dayNumber = jdFromDate(dd, mm, yy);
        int k = INT((dayNumber - 2415021.076998695) / 29.530588853);
        int monthStart = getNewMoonDay(k + 1, timeZone);
        if (monthStart > dayNumber) monthStart = getNewMoonDay(k, timeZone);
        int a11 = getLunarMonth11(yy, timeZone);
        int b11 = a11;
        int lunarYear;
        if (a11 >= monthStart) {
            lunarYear = yy;
            a11 = getLunarMonth11(yy - 1, timeZone);
        } else {
            lunarYear = yy + 1;
            b11 = getLunarMonth11(yy + 1, timeZone);
        }
        int lunarDay = dayNumber - monthStart + 1;
        int diff = INT((monthStart - a11) / 29.0);
        int lunarLeap = 0;
        int lunarMonth = diff + 11;
        if (b11 - a11 > 365) {
            int leapMonthDiff = getLeapMonthOffset(a11, timeZone);
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10;
                if (diff == leapMonthDiff) lunarLeap = 1;
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12;
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1;
        return new int[]{lunarDay, lunarMonth, lunarYear, lunarLeap};
    }

    public static int[] jdToDate(int jd) {
        int a, b, c;
        if (jd > 2299160) {
            a = jd + 32044;
            b = INT((4.0 * a + 3) / 146097.0);
            c = a - INT(b * 146097.0 / 4);
        } else {
            b = 0;
            c = jd + 32082;
        }
        int d = INT((4.0 * c + 3) / 1461.0);
        int e = c - INT(1461.0 * d / 4);
        int m = INT((5.0 * e + 2) / 153.0);
        int day = e - INT((153.0 * m + 2) / 5.0) + 1;
        int month = m + 3 - 12 * INT(m / 10.0);
        int year = b * 100 + d - 4800 + INT(m / 10.0);
        return new int[]{day, month, year};
    }

    // Convert Vietnamese lunar date to solar date. Returns {day, month, year}; {0,0,0} if leap flag is invalid.
    public static int[] lunarToSolar(int lunarDay, int lunarMonth, int lunarYear, int lunarLeap) {
        double timeZone = 7.0;
        int a11, b11;
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone);
            b11 = getLunarMonth11(lunarYear, timeZone);
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone);
            b11 = getLunarMonth11(lunarYear + 1, timeZone);
        }
        int k = INT(0.5 + (a11 - 2415021.076998695) / 29.530588853);
        int off = lunarMonth - 11;
        if (off < 0) off += 12;
        if (b11 - a11 > 365) {
            int leapOff = getLeapMonthOffset(a11, timeZone);
            int leapMonth = leapOff - 2;
            if (leapMonth < 0) leapMonth += 12;
            if (lunarLeap != 0 && lunarMonth != leapMonth) return new int[]{0,0,0};
            if (lunarLeap != 0 || off >= leapOff) off += 1;
        }
        int monthStart = getNewMoonDay(k + off, timeZone);
        return jdToDate(monthStart + lunarDay - 1);
    }

    public static String auspiciousHours(int dd, int mm, int yy) {
        // 12-bit patterns for Tý/Sửu... day pairs; 1 = traditional Hoàng Đạo hour.
        String[] patterns = {
                "110100101100", "001101001011", "110011010010",
                "101100110100", "001011001101", "010010110011"
        };
        String[] chi = {"Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"};
        String[] ranges = {"23-01", "01-03", "03-05", "05-07", "07-09", "09-11", "11-13", "13-15", "15-17", "17-19", "19-21", "21-23"};
        int dayChi = (jdFromDate(dd, mm, yy) + 1) % 12;
        String pattern = patterns[dayChi % 6];
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            if (pattern.charAt(i) == '1') {
                if (out.length() > 0) out.append(" • ");
                out.append(chi[i]).append(" ").append(ranges[i]);
            }
        }
        return out.toString();
    }

    public static String dayCanChi(int dd, int mm, int yy) {
        String[] can = {"Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý"};
        String[] chi = {"Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi"};
        int jd = jdFromDate(dd, mm, yy);
        return can[(jd + 9) % 10] + " " + chi[(jd + 1) % 12];
    }

    public static String yearCanChi(int year) {
        String[] can = {"Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý"};
        String[] chi = {"Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi"};
        return can[(year + 6) % 10] + " " + chi[(year + 8) % 12];
    }
}
