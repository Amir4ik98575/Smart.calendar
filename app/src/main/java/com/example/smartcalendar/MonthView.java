package com.example.smartcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MonthView extends View {

    private Paint headerPaint, dayPaint, todayPaint, selectedPaint;
    private int cellWidth, cellHeight, headerHeight;
    private int year, month;               // месяц 0-11
    private int todayYear, todayMonth, todayDay;
    private int selectedDay = -1;
    private String[] dayHeaders = {"Пн","Вт","Ср","Чт","Пт","Сб","Вс"};
    private OnDayClickListener dayClickListener;
    private OnMonthChangeListener monthChangeListener;
    private GestureDetector gestureDetector;

    private boolean darkTheme = false;
    private Set<String> birthdayDays = new HashSet<>();   // ключ "MM-dd"

    public interface OnDayClickListener {
        void onDayClick(int day, int month, int year);
    }

    public interface OnMonthChangeListener {
        void onMonthChanged(int year, int month);
    }

    public void setOnDayClickListener(OnDayClickListener l) {
        this.dayClickListener = l;
    }

    public void setOnMonthChangeListener(OnMonthChangeListener l) {
        this.monthChangeListener = l;
    }

    public MonthView(Context context) {
        super(context);
        init(null);
    }

    public MonthView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerPaint.setTextAlign(Paint.Align.CENTER);
        headerPaint.setTextSize(40);
        headerPaint.setFakeBoldText(true);

        dayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dayPaint.setTextAlign(Paint.Align.CENTER);
        dayPaint.setTextSize(40);
        dayPaint.setColor(Color.BLACK);

        todayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        todayPaint.setTextAlign(Paint.Align.CENTER);
        todayPaint.setTextSize(40);
        todayPaint.setColor(Color.BLACK);

        selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectedPaint.setTextAlign(Paint.Align.CENTER);
        selectedPaint.setTextSize(40);
        selectedPaint.setColor(Color.BLACK);

        Calendar cal = Calendar.getInstance();
        todayYear = cal.get(Calendar.YEAR);
        todayMonth = cal.get(Calendar.MONTH);
        todayDay = cal.get(Calendar.DAY_OF_MONTH);
        year = todayYear;
        month = todayMonth;
        selectedDay = todayDay;

        gestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (Math.abs(velocityX) > Math.abs(velocityY)) {
                    if (velocityX < 0) {
                        nextMonth();
                    } else {
                        prevMonth();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        headerHeight = 60;
        cellWidth = w / 7;
        int rows = getMonthRows(year, month);
        cellHeight = (h - headerHeight) / rows;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int normalTextColor = darkTheme ? Color.WHITE : Color.BLACK;
        int weekendColor = Color.RED;

        // Заголовки дней
        for (int i = 0; i < 7; i++) {
            int x = i * cellWidth + cellWidth / 2;
            int y = headerHeight / 2 + 15;
            Paint p = headerPaint;
            if (i >= 5) {
                p.setColor(weekendColor);
            } else {
                p.setColor(normalTextColor);
            }
            canvas.drawText(dayHeaders[i], x, y, p);
        }

        // Дни месяца
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1);
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int offset = (firstDayOfWeek + 5) % 7;   // Пн = 0
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int row = 0;
        int col = offset;

        // Фоны для сегодня и выбранного дня
        Paint todayBg = new Paint();
        todayBg.setColor(Color.rgb(255, 215, 0));   // золотой
        Paint selectedBg = new Paint();
        selectedBg.setColor(Color.rgb(179, 229, 252));   // голубой
        Paint birthdayCirclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        birthdayCirclePaint.setColor(Color.MAGENTA);

        for (int day = 1; day <= daysInMonth; day++) {
            int x = col * cellWidth + cellWidth / 2;
            int y = headerHeight + row * cellHeight + cellHeight / 2 + 12;

            // Фон сегодня
            if (year == todayYear && month == todayMonth && day == todayDay) {
                canvas.drawRect(col * cellWidth, headerHeight + row * cellHeight,
                        (col + 1) * cellWidth, headerHeight + (row + 1) * cellHeight, todayBg);
            }
            // Фон выбранного дня
            else if (day == selectedDay && month == getCurrentMonth() && year == getCurrentYear()) {
                canvas.drawRect(col * cellWidth, headerHeight + row * cellHeight,
                        (col + 1) * cellWidth, headerHeight + (row + 1) * cellHeight, selectedBg);
            }

            // Фиолетовый кружочек для дня рождения
            String key = String.format(Locale.getDefault(), "%02d-%02d", month + 1, day);
            if (birthdayDays.contains(key)) {
                int cx = col * cellWidth + cellWidth / 2;
                int cy = headerHeight + row * cellHeight + cellHeight / 2;
                int radius = Math.min(cellWidth, cellHeight) / 2 - 4;
                canvas.drawCircle(cx, cy, radius, birthdayCirclePaint);
            }

            // Цвет текста дня
            boolean weekend = (col >= 5);
            Paint textPaint = weekend ? getRedPaint(dayPaint) : dayPaint;
            textPaint.setColor(weekend ? weekendColor : normalTextColor);
            canvas.drawText(String.valueOf(day), x, y, textPaint);

            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }
    }

    private Paint getRedPaint(Paint base) {
        return base;
    }

    public void setDarkTheme(boolean dark) {
        this.darkTheme = dark;
        invalidate();
    }

    public void setBirthdayDays(Set<String> days) {
        this.birthdayDays = days != null ? days : new HashSet<>();
        invalidate();
    }

    private int getMonthRows(int year, int month) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1);
        int days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int firstDay = cal.get(Calendar.DAY_OF_WEEK);
        int offset = (firstDay + 5) % 7;
        return (int) Math.ceil((offset + days) / 7.0);
    }

    public void setMonth(int year, int month) {
        this.year = year;
        this.month = month;
        requestLayout();
        invalidate();
    }

    public int getCurrentYear() { return year; }
    public int getCurrentMonth() { return month; }

    public void prevMonth() {
        if (month == 0) {
            year--;
            month = 11;
        } else {
            month--;
        }
        invalidate();
        if (monthChangeListener != null) {
            monthChangeListener.onMonthChanged(year, month);
        }
    }

    public void nextMonth() {
        if (month == 11) {
            year++;
            month = 0;
        } else {
            month++;
        }
        invalidate();
        if (monthChangeListener != null) {
            monthChangeListener.onMonthChanged(year, month);
        }
    }

    public int getSelectedDay() { return selectedDay; }

    public void setSelectedDay(int day) {
        this.selectedDay = day;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gestureDetector.onTouchEvent(event);
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();
            if (y < headerHeight) return false;

            int row = (int) ((y - headerHeight) / cellHeight);
            int col = (int) (x / cellWidth);
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, 1);
            int firstDay = cal.get(Calendar.DAY_OF_WEEK);
            int offset = (firstDay + 5) % 7;
            int day = (row * 7 + col) - offset + 1;
            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

            if (day >= 1 && day <= daysInMonth) {
                selectedDay = day;
                invalidate();
                if (dayClickListener != null) dayClickListener.onDayClick(day, month, year);
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
}