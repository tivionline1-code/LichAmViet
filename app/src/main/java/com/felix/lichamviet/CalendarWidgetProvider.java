package com.felix.lichamviet;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class CalendarWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle newOptions) {
        update(context, manager, id);
    }

    private static void update(Context context, AppWidgetManager manager, int id) {
        Calendar now = Calendar.getInstance();
        int d=now.get(Calendar.DAY_OF_MONTH), m=now.get(Calendar.MONTH)+1, y=now.get(Calendar.YEAR);
        int[] l=LunarCalendar.solarToLunar(d,m,y);
        String[] week={"Chủ Nhật","Thứ Hai","Thứ Ba","Thứ Tư","Thứ Năm","Thứ Sáu","Thứ Bảy"};
        RemoteViews v=new RemoteViews(context.getPackageName(),R.layout.widget_calendar);
        v.setTextViewText(R.id.widgetDay,String.valueOf(d));
        v.setTextViewText(R.id.widgetWeekday,week[now.get(Calendar.DAY_OF_WEEK)-1]);
        v.setTextViewText(R.id.widgetSolar,m+"/"+y);
        v.setTextViewText(R.id.widgetLunar,"Âm "+l[0]+"/"+l[1]+" • "+LunarCalendar.yearCanChi(l[2]));
        v.setTextViewText(R.id.widgetTerm,"Tiết khí: "+SolarTermUtils.currentTerm(d,m,y));

        Bundle opts=manager.getAppWidgetOptions(id);
        int minWidth=opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250);
        v.setViewVisibility(R.id.widgetTerm, minWidth >= 280 ? View.VISIBLE : View.GONE);
        v.setTextViewTextSize(R.id.widgetDay, android.util.TypedValue.COMPLEX_UNIT_SP, minWidth < 180 ? 32 : 42);

        Intent open=new Intent(context,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(context,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.widgetRoot,pi);
        manager.updateAppWidget(id,v);
    }
}
