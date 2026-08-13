package com.felix.lichamviet;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.Toast;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Calendar shown = Calendar.getInstance();
    private final Calendar selected = Calendar.getInstance();
    private TextView monthTitle, solarTitle, lunarTitle, detailTitle, holidayTitle, hoursTitle, solarTermTitle, converterResult;
    private GridLayout grid;
    private LinearLayout calendarSection, converterSection;
    private int accent = Color.rgb(179, 38, 30);
    private int text = Color.rgb(45, 45, 45);
    private int muted = Color.rgb(105, 105, 105);
    private int soft = Color.rgb(255, 249, 245);
    private int background = Color.WHITE;
    private boolean darkMode;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        darkMode = getSharedPreferences("settings", MODE_PRIVATE).getBoolean("dark", false);
        applyPalette();
        shown.set(Calendar.DAY_OF_MONTH, 1);
        buildUi();
        renderMonth();
        updateSelected();
    }


    private void applyPalette() {
        if (darkMode) {
            background = Color.rgb(24, 24, 24);
            text = Color.rgb(238, 238, 238);
            muted = Color.rgb(180, 180, 180);
            soft = Color.rgb(48, 39, 36);
            accent = Color.rgb(255, 138, 128);
        } else {
            background = Color.WHITE;
            text = Color.rgb(45,45,45);
            muted = Color.rgb(105,105,105);
            soft = Color.rgb(255,249,245);
            accent = Color.rgb(179,38,30);
        }
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView tv(String s, float sp, int c) {
        TextView v = new TextView(this);
        v.setText(s); v.setTextSize(sp); v.setTextColor(c); v.setGravity(Gravity.CENTER);
        v.setPadding(dp(4), dp(6), dp(4), dp(6));
        return v;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(10), dp(14), dp(24));
        root.setBackgroundColor(background);
        scroll.addView(root);

        TextView appName = tv("LỊCH ÂM VIỆT", 13, accent);
        appName.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(appName);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER);
        Button tabCalendar = button("Lịch tháng");
        Button tabConvert = button("Đổi ngày");
        tabs.addView(tabCalendar, new LinearLayout.LayoutParams(0, dp(46), 1));
        tabs.addView(tabConvert, new LinearLayout.LayoutParams(0, dp(46), 1));
        root.addView(tabs);

        calendarSection = new LinearLayout(this);
        calendarSection.setOrientation(LinearLayout.VERTICAL);
        root.addView(calendarSection);

        solarTitle = tv("", 44, accent); solarTitle.setTypeface(Typeface.DEFAULT_BOLD);
        lunarTitle = tv("", 22, text);
        detailTitle = tv("", 15, muted);
        holidayTitle = tv("", 14, accent); holidayTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hoursTitle = tv("", 13, muted);
        solarTermTitle = tv("", 13, muted);
        calendarSection.addView(solarTitle);
        calendarSection.addView(lunarTitle);
        calendarSection.addView(detailTitle);
        calendarSection.addView(holidayTitle);
        calendarSection.addView(hoursTitle);
        calendarSection.addView(solarTermTitle);

        LinearLayout nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(0, dp(12), 0, dp(6));
        Button prev = button("‹");
        Button next = button("›");
        monthTitle = tv("", 20, text); monthTitle.setTypeface(Typeface.DEFAULT_BOLD);
        nav.addView(prev, new LinearLayout.LayoutParams(0, dp(50), 1));
        nav.addView(monthTitle, new LinearLayout.LayoutParams(0, dp(50), 3));
        nav.addView(next, new LinearLayout.LayoutParams(0, dp(50), 1));
        calendarSection.addView(nav);

        Button today = button("Hôm nay");
        calendarSection.addView(today, new LinearLayout.LayoutParams(-1, dp(46)));

        GridLayout heads = new GridLayout(this); heads.setColumnCount(7); heads.setPadding(0, dp(8), 0, 0);
        String[] names = {"T2","T3","T4","T5","T6","T7","CN"};
        for (String n : names) {
            TextView h = tv(n, 13, n.equals("CN") ? accent : muted);
            heads.addView(h, new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED,1,1f), GridLayout.spec(GridLayout.UNDEFINED,1,1f)));
        }
        calendarSection.addView(heads, new LinearLayout.LayoutParams(-1, dp(36)));

        grid = new GridLayout(this); grid.setColumnCount(7); grid.setRowCount(6);
        calendarSection.addView(grid, new LinearLayout.LayoutParams(-1, dp(414)));

        converterSection = buildConverter();
        converterSection.setVisibility(View.GONE);
        root.addView(converterSection);

        LinearLayout settings = new LinearLayout(this);
        settings.setOrientation(LinearLayout.VERTICAL);
        settings.setPadding(0, dp(12), 0, 0);
        TextView settingsTitle = tv("CÀI ĐẶT NHANH", 14, accent);
        settingsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        settings.addView(settingsTitle);

        Switch darkSwitch = new Switch(this);
        darkSwitch.setText("Giao diện tối"); darkSwitch.setTextColor(text); darkSwitch.setChecked(darkMode);
        settings.addView(darkSwitch);

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        Switch reminderSwitch = new Switch(this);
        reminderSwitch.setText("Nhắc mùng 1 và ngày rằm lúc 7:00"); reminderSwitch.setTextColor(text);
        reminderSwitch.setChecked(prefs.getBoolean("reminders", false));
        settings.addView(reminderSwitch);
        root.addView(settings);

        darkSwitch.setOnCheckedChangeListener((buttonView, checked) -> {
            prefs.edit().putBoolean("dark", checked).apply();
            recreate();
        });
        reminderSwitch.setOnCheckedChangeListener((buttonView, checked) -> {
            prefs.edit().putBoolean("reminders", checked).apply();
            if (checked) {
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 77);
                ReminderScheduler.schedule(this);
                Toast.makeText(this, "Đã bật nhắc lịch âm lúc 7:00", Toast.LENGTH_SHORT).show();
            } else {
                ReminderScheduler.cancel(this);
                Toast.makeText(this, "Đã tắt nhắc lịch âm", Toast.LENGTH_SHORT).show();
            }
        });

        TextView foot = tv("UTC+7 • Hoạt động offline • Widget co giãn • v3.0", 12, muted);
        foot.setPadding(0, dp(12), 0, 0); root.addView(foot);

        tabCalendar.setOnClickListener(v -> {
            calendarSection.setVisibility(View.VISIBLE);
            converterSection.setVisibility(View.GONE);
        });
        tabConvert.setOnClickListener(v -> {
            calendarSection.setVisibility(View.GONE);
            converterSection.setVisibility(View.VISIBLE);
        });
        prev.setOnClickListener(v -> { shown.add(Calendar.MONTH, -1); renderMonth(); });
        next.setOnClickListener(v -> { shown.add(Calendar.MONTH, 1); renderMonth(); });
        today.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            shown.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), 1);
            selected.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            renderMonth(); updateSelected();
        });
        setContentView(scroll);
    }

    private LinearLayout buildConverter() {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(0, dp(14), 0, 0);

        TextView title = tv("ĐỔI NGÀY ÂM ↔ DƯƠNG", 20, text);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        section.addView(title);
        TextView hint = tv("Nhập ngày/tháng/năm. Chọn ‘tháng nhuận’ chỉ khi đổi từ Âm sang Dương.", 13, muted);
        section.addView(hint);

        LinearLayout inputs = new LinearLayout(this);
        inputs.setOrientation(LinearLayout.HORIZONTAL);
        EditText day = numberField("Ngày");
        EditText month = numberField("Tháng");
        EditText year = numberField("Năm");
        inputs.addView(day, new LinearLayout.LayoutParams(0, dp(58), 1));
        inputs.addView(month, new LinearLayout.LayoutParams(0, dp(58), 1));
        inputs.addView(year, new LinearLayout.LayoutParams(0, dp(58), 1.35f));
        section.addView(inputs);

        CheckBox leap = new CheckBox(this);
        leap.setText("Tháng âm nhuận");
        leap.setTextColor(text);
        section.addView(leap);

        LinearLayout actions = new LinearLayout(this);
        Button solarToLunar = button("Dương → Âm");
        Button lunarToSolar = button("Âm → Dương");
        actions.addView(solarToLunar, new LinearLayout.LayoutParams(0, dp(50), 1));
        actions.addView(lunarToSolar, new LinearLayout.LayoutParams(0, dp(50), 1));
        section.addView(actions);

        converterResult = tv("", 18, accent);
        converterResult.setTypeface(Typeface.DEFAULT_BOLD);
        converterResult.setPadding(dp(8), dp(20), dp(8), dp(20));
        converterResult.setBackgroundColor(soft);
        section.addView(converterResult, new LinearLayout.LayoutParams(-1, -2));

        Calendar now = Calendar.getInstance();
        day.setText(String.valueOf(now.get(Calendar.DAY_OF_MONTH)));
        month.setText(String.valueOf(now.get(Calendar.MONTH) + 1));
        year.setText(String.valueOf(now.get(Calendar.YEAR)));

        solarToLunar.setOnClickListener(v -> {
            int[] values = readDate(day, month, year);
            if (values == null) return;
            int[] l = LunarCalendar.solarToLunar(values[0], values[1], values[2]);
            converterResult.setText("Âm lịch\n" + l[0] + "/" + l[1] + "/" + l[2] + (l[3] == 1 ? " (nhuận)" : "")
                    + "\nNăm " + LunarCalendar.yearCanChi(l[2]));
        });

        lunarToSolar.setOnClickListener(v -> {
            int[] values = readDate(day, month, year);
            if (values == null) return;
            int[] s = LunarCalendar.lunarToSolar(values[0], values[1], values[2], leap.isChecked() ? 1 : 0);
            if (s[0] == 0) {
                converterResult.setText("Tháng nhuận không hợp lệ cho năm âm đã nhập.");
                return;
            }
            converterResult.setText("Dương lịch\n" + s[0] + "/" + s[1] + "/" + s[2]
                    + "\nNgày " + LunarCalendar.dayCanChi(s[0], s[1], s[2]));
        });
        return section;
    }

    private EditText numberField(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setGravity(Gravity.CENTER);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setTextColor(text);
        e.setHintTextColor(muted);
        return e;
    }

    private int[] readDate(EditText day, EditText month, EditText year) {
        try {
            int d = Integer.parseInt(day.getText().toString().trim());
            int m = Integer.parseInt(month.getText().toString().trim());
            int y = Integer.parseInt(year.getText().toString().trim());
            if (d < 1 || d > 31 || m < 1 || m > 12 || y < 1800 || y > 2199) throw new Exception();
            return new int[]{d,m,y};
        } catch (Exception ex) {
            Toast.makeText(this, "Ngày không hợp lệ (hỗ trợ năm 1800–2199).", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void renderMonth() {
        grid.removeAllViews();
        int year = shown.get(Calendar.YEAR), month = shown.get(Calendar.MONTH);
        String monthName = new DateFormatSymbols(new Locale("vi","VN")).getMonths()[month];
        monthTitle.setText(monthName.substring(0,1).toUpperCase() + monthName.substring(1) + " " + year);

        Calendar first = (Calendar) shown.clone(); first.set(Calendar.DAY_OF_MONTH, 1);
        int dow = first.get(Calendar.DAY_OF_WEEK);
        int mondayIndex = (dow + 5) % 7;
        Calendar cell = (Calendar) first.clone(); cell.add(Calendar.DAY_OF_MONTH, -mondayIndex);

        Calendar now = Calendar.getInstance();
        for (int i=0; i<42; i++) {
            int d = cell.get(Calendar.DAY_OF_MONTH), m = cell.get(Calendar.MONTH)+1, y = cell.get(Calendar.YEAR);
            int[] lunar = LunarCalendar.solarToLunar(d,m,y);
            LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER);
            box.setPadding(dp(2),dp(4),dp(2),dp(4));
            boolean inMonth = cell.get(Calendar.MONTH)==month;
            boolean isToday = d==now.get(Calendar.DAY_OF_MONTH) && cell.get(Calendar.MONTH)==now.get(Calendar.MONTH) && y==now.get(Calendar.YEAR);
            boolean isSelected = d==selected.get(Calendar.DAY_OF_MONTH) && cell.get(Calendar.MONTH)==selected.get(Calendar.MONTH) && y==selected.get(Calendar.YEAR);
            boolean hasHoliday = !HolidayUtils.lunarHoliday(lunar[0], lunar[1]).isEmpty() || !HolidayUtils.solarHoliday(d,m).isEmpty();
            int solarColor = inMonth ? (cell.get(Calendar.DAY_OF_WEEK)==Calendar.SUNDAY ? accent : text) : Color.LTGRAY;
            TextView s = tv(String.valueOf(d), 17, solarColor);
            if (isToday || isSelected || hasHoliday) s.setTypeface(Typeface.DEFAULT_BOLD);
            String lunarLabel = lunar[0] == 1 ? lunar[0]+"/"+lunar[1] : String.valueOf(lunar[0]);
            TextView l = tv(lunarLabel, 11, inMonth ? (hasHoliday ? accent : muted) : Color.LTGRAY);
            if (isToday) box.setBackgroundColor(Color.rgb(255,236,230));
            else if (isSelected) box.setBackgroundColor(Color.rgb(255,245,238));
            box.addView(s, new LinearLayout.LayoutParams(-1,0,1)); box.addView(l, new LinearLayout.LayoutParams(-1,0,1));
            final int fd=d, fm=m, fy=y;
            box.setOnClickListener(v -> { selected.set(fy,fm-1,fd); shown.set(fy,fm-1,1); renderMonth(); updateSelected(); });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(i/7,1,1f), GridLayout.spec(i%7,1,1f));
            lp.width=0; lp.height=0; lp.setMargins(dp(1),dp(1),dp(1),dp(1));
            grid.addView(box,lp);
            cell.add(Calendar.DAY_OF_MONTH,1);
        }
    }

    private void updateSelected() {
        int d=selected.get(Calendar.DAY_OF_MONTH), m=selected.get(Calendar.MONTH)+1, y=selected.get(Calendar.YEAR);
        int[] l=LunarCalendar.solarToLunar(d,m,y);
        String[] weekdays={"Chủ Nhật","Thứ Hai","Thứ Ba","Thứ Tư","Thứ Năm","Thứ Sáu","Thứ Bảy"};
        solarTitle.setText(String.valueOf(d));
        lunarTitle.setText("Âm lịch: " + l[0] + "/" + l[1] + "/" + l[2] + (l[3]==1?" (nhuận)":""));
        detailTitle.setText(weekdays[selected.get(Calendar.DAY_OF_WEEK)-1] + ", " + d + "/" + m + "/" + y
                + "\nNgày " + LunarCalendar.dayCanChi(d,m,y) + " • Năm " + LunarCalendar.yearCanChi(l[2]));
        holidayTitle.setText(HolidayUtils.combinedHoliday(d,m,l[0],l[1]));
        hoursTitle.setText("Giờ hoàng đạo: " + LunarCalendar.auspiciousHours(d,m,y));
        solarTermTitle.setText("Tiết khí: " + SolarTermUtils.termWithProgress(d,m,y));
    }
}
