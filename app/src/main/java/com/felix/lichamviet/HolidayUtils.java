package com.felix.lichamviet;

import java.util.ArrayList;
import java.util.List;

public final class HolidayUtils {
    private HolidayUtils() {}

    public static String lunarHoliday(int day, int month) {
        if (day == 1 && month == 1) return "Tết Nguyên Đán";
        if (day == 15 && month == 1) return "Rằm tháng Giêng (Nguyên Tiêu)";
        if (day == 3 && month == 3) return "Tết Hàn Thực";
        if (day == 10 && month == 3) return "Giỗ Tổ Hùng Vương";
        if (day == 15 && month == 4) return "Lễ Phật Đản";
        if (day == 5 && month == 5) return "Tết Đoan Ngọ";
        if (day == 15 && month == 7) return "Vu Lan / Rằm tháng Bảy";
        if (day == 15 && month == 8) return "Tết Trung Thu";
        if (day == 23 && month == 12) return "Ông Công Ông Táo";
        return "";
    }

    public static String solarHoliday(int day, int month) {
        if (day == 1 && month == 1) return "Tết Dương lịch";
        if (day == 30 && month == 4) return "Ngày Giải phóng miền Nam";
        if (day == 1 && month == 5) return "Ngày Quốc tế Lao động";
        if (day == 2 && month == 9) return "Quốc khánh Việt Nam";
        if (day == 20 && month == 10) return "Ngày Phụ nữ Việt Nam";
        if (day == 20 && month == 11) return "Ngày Nhà giáo Việt Nam";
        return "";
    }

    public static String combinedHoliday(int solarDay, int solarMonth, int lunarDay, int lunarMonth) {
        List<String> names = new ArrayList<>();
        String s = solarHoliday(solarDay, solarMonth);
        String l = lunarHoliday(lunarDay, lunarMonth);
        if (!s.isEmpty()) names.add(s);
        if (!l.isEmpty()) names.add(l);
        if (names.isEmpty()) return "Không có ngày lễ nổi bật";
        return join(names, " • ");
    }

    private static String join(List<String> list, String sep) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) b.append(sep);
            b.append(list.get(i));
        }
        return b.toString();
    }
}
