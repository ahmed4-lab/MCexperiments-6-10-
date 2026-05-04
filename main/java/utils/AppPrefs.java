package com.instabusiness.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPrefs {

    private static final String PREF_NAME = "ib_prefs";
    private static final String KEY_ONBOARDED = "onboarded";
    private static final String KEY_BRAND_NAME = "brand_name";
    private static final String KEY_BRAND_CITY = "brand_city";
    private static final String KEY_BIZ_TYPE   = "biz_type";
    private static final String KEY_GOAL       = "campaign_goal";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isOnboarded(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ONBOARDED, false);
    }

    public static void setOnboarded(Context ctx, String brandName, String city,
                                     String bizType, String goal) {
        prefs(ctx).edit()
            .putBoolean(KEY_ONBOARDED, true)
            .putString(KEY_BRAND_NAME, brandName)
            .putString(KEY_BRAND_CITY, city)
            .putString(KEY_BIZ_TYPE, bizType)
            .putString(KEY_GOAL, goal)
            .apply();
    }

    public static String getBrandName(Context ctx) {
        return prefs(ctx).getString(KEY_BRAND_NAME, "My Brand");
    }

    public static String getBrandCity(Context ctx) {
        return prefs(ctx).getString(KEY_BRAND_CITY, "Bangalore");
    }

    public static String getBizType(Context ctx) {
        return prefs(ctx).getString(KEY_BIZ_TYPE, "");
    }

    public static String getGoal(Context ctx) {
        return prefs(ctx).getString(KEY_GOAL, "");
    }

    public static void clear(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }
}
