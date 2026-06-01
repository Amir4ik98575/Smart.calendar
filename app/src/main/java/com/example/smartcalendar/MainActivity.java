package com.example.smartcalendar;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends BaseActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private MonthView monthView;
    private TextView tvMonthYear;
    private Button btnAddNote, btnAddTodo, btnAddBirthday, btnEvents;
    private String selectedDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DatabaseHelper(this);

        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        monthView = findViewById(R.id.month_view);
        tvMonthYear = findViewById(R.id.tv_month_year);
        btnAddNote = findViewById(R.id.btn_add_note);
        btnAddTodo = findViewById(R.id.btn_add_todo);
        btnAddBirthday = findViewById(R.id.btn_add_birthday);
        btnEvents = findViewById(R.id.btn_events);

        applyThemeColors();

        findViewById(R.id.btn_menu).setOnClickListener(v -> drawerLayout.openDrawer(navView));
        findViewById(R.id.btn_info).setOnClickListener(v -> showInfoDialog());

        // Кнопки-стрелки
        findViewById(R.id.btn_prev_month).setOnClickListener(v -> monthView.prevMonth());
        findViewById(R.id.btn_next_month).setOnClickListener(v -> monthView.nextMonth());

        // Инициализация даты
        Calendar today = Calendar.getInstance();
        selectedDate = formatDate(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
        monthView.setMonth(today.get(Calendar.YEAR), today.get(Calendar.MONTH));
        monthView.setSelectedDay(today.get(Calendar.DAY_OF_MONTH));
        updateMonthYear();
        updateBottomButtons();

        // Слушатель клика по дню
        monthView.setOnDayClickListener((day, month, year) -> {
            selectedDate = formatDate(year, month, day);
            updateBottomButtons();
        });

        // Слушатель смены месяца (свайп или кнопки)
        monthView.setOnMonthChangeListener((year, month) -> {
            // При смене месяца сбрасываем выбранный день на 1
            monthView.setSelectedDay(1);
            selectedDate = formatDate(year, month, 1);
            updateMonthYear();
            updateBottomButtons();
        });

        btnAddNote.setOnClickListener(v -> openEvents("note"));
        btnAddTodo.setOnClickListener(v -> openEvents("todo"));
        btnAddBirthday.setOnClickListener(v -> openEvents("birthday"));
        btnEvents.setOnClickListener(v -> openEvents(null));

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_change_theme) {
                toggleTheme();
            } else if (id == R.id.menu_go_to_month) {
                showMonthPicker();
            } else if (id == R.id.menu_today) {
                goToToday();
            } else if (id == R.id.menu_trash) {
                startActivity(new Intent(this, TrashActivity.class));
            }
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void applyThemeColors() {
        boolean dark = isDarkTheme();

        // Заголовок и месяц – всегда чёрные на белом
        int headerTextColor = Color.BLACK;
        int headerBgColor = Color.WHITE;

        TextView tvTitle = findViewById(R.id.tv_title);
        if (tvTitle != null) {
            tvTitle.setTextColor(headerTextColor);
            tvTitle.setBackgroundColor(headerBgColor);
        }
        if (tvMonthYear != null) {
            tvMonthYear.setTextColor(headerTextColor);
            tvMonthYear.setBackgroundColor(headerBgColor);
        }

        int textColor = dark ? Color.WHITE : Color.BLACK;
        int bgColor = dark ? Color.DKGRAY : Color.WHITE;
        int buttonTextColor = dark ? Color.BLACK : Color.WHITE;
        int buttonBgColor = dark ? Color.GRAY : getResources().getColor(R.color.colorPrimary);

        int[] buttonIds = {R.id.btn_add_note, R.id.btn_add_todo, R.id.btn_add_birthday, R.id.btn_events};
        for (int id : buttonIds) {
            Button btn = findViewById(id);
            if (btn != null) {
                btn.setTextColor(buttonTextColor);
                btn.setBackgroundColor(buttonBgColor);
            }
        }

        if (monthView != null) {
            monthView.setDarkTheme(dark);
        }

        View root = findViewById(android.R.id.content);
        if (root != null) root.setBackgroundColor(bgColor);

        if (navView != null) {
            navView.setItemTextColor(android.content.res.ColorStateList.valueOf(textColor));
        }
    }

    private void updateMonthYear() {
        String[] months = {"Январь","Февраль","Март","Апрель","Май","Июнь",
                "Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"};
        String text = months[monthView.getCurrentMonth()] + " " + monthView.getCurrentYear();
        tvMonthYear.setText(text);
    }

    private String formatDate(int year, int month, int day) {
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
    }

    private void updateBottomButtons() {
        String displayDate = dateFormat.format(parseDate(selectedDate));
        btnAddNote.setText(getString(R.string.add_note, displayDate));
        btnAddTodo.setText(getString(R.string.add_todo, displayDate));
        btnAddBirthday.setText(getString(R.string.add_birthday, displayDate));
        btnEvents.setText(getString(R.string.events_on, displayDate));
    }

    private java.util.Date parseDate(String yyyyMMdd) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(yyyyMMdd);
        } catch (Exception e) {
            return new java.util.Date();
        }
    }

    private void openEvents(String action) {
        Intent intent = new Intent(this, EventsActivity.class);
        intent.putExtra("date", selectedDate);
        intent.putExtra("action", action);
        startActivity(intent);
    }

    private void showInfoDialog() {
        new AlertDialog.Builder(this, getDialogTheme())
                .setMessage(R.string.info_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void showMonthPicker() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_month_picker, null);
        NumberPicker pickerMonth = view.findViewById(R.id.picker_month);
        NumberPicker pickerYear = view.findViewById(R.id.picker_year);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnOk = view.findViewById(R.id.btn_ok);

        String[] monthNames = {"Январь","Февраль","Март","Апрель","Май","Июнь",
                "Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"};
        pickerMonth.setMinValue(0);
        pickerMonth.setMaxValue(11);
        pickerMonth.setDisplayedValues(monthNames);
        pickerMonth.setValue(monthView.getCurrentMonth());

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        pickerYear.setMinValue(currentYear - 100);
        pickerYear.setMaxValue(currentYear + 100);
        pickerYear.setValue(monthView.getCurrentYear());

        AlertDialog dialog = new AlertDialog.Builder(this, getDialogTheme())
                .setView(view)
                .create();
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnOk.setOnClickListener(v -> {
            int m = pickerMonth.getValue();
            int y = pickerYear.getValue();
            monthView.setMonth(y, m);
            monthView.setSelectedDay(1);
            selectedDate = formatDate(y, m, 1);
            updateMonthYear();
            updateBottomButtons();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void goToToday() {
        Calendar today = Calendar.getInstance();
        monthView.setMonth(today.get(Calendar.YEAR), today.get(Calendar.MONTH));
        monthView.setSelectedDay(today.get(Calendar.DAY_OF_MONTH));
        selectedDate = formatDate(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
        updateMonthYear();
        updateBottomButtons();
    }

    private void loadBirthdayDays() {
        List<Event> birthdays = db.getAllBirthdays();
        Set<String> days = new HashSet<>();
        for (Event e : birthdays) {
            String monthDay = e.getDate().substring(5);
            days.add(monthDay);
        }
        if (monthView != null) {
            monthView.setBirthdayDays(days);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBirthdayDays();
        applyThemeColors();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (monthView != null) {
            outState.putInt("year", monthView.getCurrentYear());
            outState.putInt("month", monthView.getCurrentMonth());
            outState.putInt("day", monthView.getSelectedDay());
            outState.putString("selectedDate", selectedDate);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        int year = savedInstanceState.getInt("year");
        int month = savedInstanceState.getInt("month");
        int day = savedInstanceState.getInt("day");
        selectedDate = savedInstanceState.getString("selectedDate");
        if (monthView != null) {
            monthView.setMonth(year, month);
            monthView.setSelectedDay(day);
        }
        updateMonthYear();
        updateBottomButtons();
        loadBirthdayDays();
    }
}