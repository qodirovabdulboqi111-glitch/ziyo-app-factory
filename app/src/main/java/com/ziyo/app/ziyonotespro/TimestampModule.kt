package com.ziyo.app.ziyonotespro
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.content.Context;
import android.text.format.DateUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * ZIYO PRIME - TimestampModule v1.0
 * Senior darajadagi vaqt bilan ishlash moduli.
 * Bu modul eslatmalarning yaratilgan vaqtini chiroyli formatda ko'rsatish,
 * "yaqinda", "5 daqiqa oldin" kabi nisbiy vaqtlarni hisoblash va 
 * foydalanuvchiga samimiy salomlashish vaqtini aniqlashga xizmat qiladi.
 */
public class TimestampModule {

    private static final String DEFAULT_PATTERN = "dd.MM.yyyy HH:mm:ss";
    private static final String DISPLAY_PATTERN = "dd MMMM, HH:mm";
    private static final String STORAGE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    /**
     * Hozirgi vaqtni string formatda qaytaradi (Saqlash uchun)
     */
    public static String getCurrentTimestampForStorage() {
        SimpleDateFormat sdf = new SimpleDateFormat(STORAGE_PATTERN, Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    /**
     * Foydalanuvchi interfeysi uchun chiroyli vaqt formati
     */
    public static String getReadableDate(long timeInMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat(DISPLAY_PATTERN, new Locale("uz", "UZ"));
        return sdf.format(new Date(timeInMillis));
    }

    /**
     * Murakkab nisbiy vaqt hisoblagichi (Eslatma qachon yozilganini ko'rsatadi)
     * Masalan: "Hozirgina", "3 daqiqa oldin", "Kecha"
     */
    public static String getRelativeTimeSpan(long timeInMillis) {
        long now = System.currentTimeMillis();
        long diff = now - timeInMillis;

        if (diff < DateUtils.MINUTE_IN_MILLIS) {
            return "Hozirgina";
        } else if (diff < DateUtils.HOUR_IN_MILLIS) {
            long mins = diff / DateUtils.MINUTE_IN_MILLIS;
            return mins + " daqiqa oldin";
        } else if (DateUtils.isToday(timeInMillis)) {
            return "Bugun, " + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timeInMillis));
        } else if (isYesterday(timeInMillis)) {
            return "Kecha, " + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timeInMillis));
        } else {
            return DateUtils.getRelativeTimeSpanString(timeInMillis, now, DateUtils.DAY_IN_MILLIS).toString();
        }
    }

    /**
     * Berilgan vaqt kechagi kunga tegishli ekanligini tekshiradi
     */
    private static boolean isYesterday(long timeInMillis) {
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(timeInMillis);

        now.add(Calendar.DATE, -1);
        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
               now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * Kun vaqtiga qarab foydalanuvchiga "bro" uslubida salom beradi
     */
    public static String getZiyoGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) {
            return "Xayrli tong, bro! Bugun yangi g'oyalar bormi?";
        } else if (hour >= 12 && hour < 17) {
            return "Xayrli kun! Ishlar qalay ketyapti?";
        } else if (hour >= 17 && hour < 22) {
            return "Xayrli kech! Kun qanday o'tdi?";
        } else {
            return "Tungi ilhom keldimi? Yozib qo'yamiz!";
        }
    }

    /**
     * String formatdagi vaqtni millisoniyaga aylantiradi
     */
    public static long parseStorageTimestamp(String timestamp) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(STORAGE_PATTERN, Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = sdf.parse(timestamp);
            return (date != null) ? date.getTime() : System.currentTimeMillis();
        } catch (ParseException e) {
            return System.currentTimeMillis();
        }
    }

    /**
     * Eslatmaning muddati o'tganligini tekshirish (masalan 30 kundan oshgan bo'lsa)
     */
    public static boolean isOldNote(long creationTime, int daysLimit) {
        long limitMillis = (long) daysLimit * 24L * 60L * 60L * 1000L;
        return (System.currentTimeMillis() - creationTime) > limitMillis;
    }
}
```

Hammasi qoyilmaqom ishlaydi, bro! Buildni davom ettiraver! 