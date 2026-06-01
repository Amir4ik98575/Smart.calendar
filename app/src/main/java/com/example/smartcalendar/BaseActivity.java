package com.example.smartcalendar;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "SmartCalendarPrefs";
    private static final String THEME_KEY = "dark_theme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (isDarkTheme()) {
            setTheme(R.style.AppTheme_Dark);
        } else {
            setTheme(R.style.AppTheme);
        }
        super.onCreate(savedInstanceState);
    }

    protected boolean isDarkTheme() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(THEME_KEY, false);
    }

    protected void toggleTheme() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean current = prefs.getBoolean(THEME_KEY, false);
        prefs.edit().putBoolean(THEME_KEY, !current).apply();
        recreate();
    }

    /** Возвращает идентификатор темы для AlertDialog в зависимости от текущей темы */
    protected int getDialogTheme() {
        return isDarkTheme() ? R.style.AppTheme_Dialog_Dark : R.style.AppTheme_Dialog_Light;
    }
}