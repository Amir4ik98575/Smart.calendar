package com.example.smartcalendar;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "smart_calendar.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_EVENTS = "events";
    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_TYPE = "type";
    private static final String COL_CONTENT = "content";
    private static final String COL_DELETED = "deleted";
    private static final String COL_DELETED_AT = "deleted_at";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE_EVENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_CONTENT + " TEXT, " +
                COL_DELETED + " INTEGER DEFAULT 0, " +
                COL_DELETED_AT + " INTEGER DEFAULT 0)";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    public long insertEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DATE, event.getDate());
        values.put(COL_TYPE, event.getType());
        values.put(COL_CONTENT, event.getContent());
        values.put(COL_DELETED, event.isDeleted() ? 1 : 0);
        values.put(COL_DELETED_AT, event.getDeletedAt());
        return db.insert(TABLE_EVENTS, null, values);
    }

    public void updateEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DATE, event.getDate());
        values.put(COL_TYPE, event.getType());
        values.put(COL_CONTENT, event.getContent());
        values.put(COL_DELETED, event.isDeleted() ? 1 : 0);
        values.put(COL_DELETED_AT, event.getDeletedAt());
        db.update(TABLE_EVENTS, values, COL_ID + "=?", new String[]{String.valueOf(event.getId())});
    }

    public void deleteEventPermanently(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_EVENTS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Получить все активные события на дату
    public List<Event> getEventsByDate(String date) {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // Активные обычные события (note, todo) на конкретную дату
        Cursor c = db.query(TABLE_EVENTS, null,
                COL_DATE + "=? AND " + COL_DELETED + "=0 AND " + COL_TYPE + " != 'birthday'",
                new String[]{date}, null, null, null);
        if (c.moveToFirst()) {
            do {
                events.add(cursorToEvent(c));
            } while (c.moveToNext());
        }
        c.close();

        // Дни рождения: игнорируем год, ищем по месяцу и дню
        String monthDay = date.substring(5); // "MM-dd"
        Cursor cBirth = db.query(TABLE_EVENTS, null,
                COL_DELETED + "=0 AND " + COL_TYPE + "='birthday' AND substr(" + COL_DATE + ",6) = ?",
                new String[]{monthDay}, null, null, null);
        if (cBirth.moveToFirst()) {
            do {
                events.add(cursorToEvent(cBirth));
            } while (cBirth.moveToNext());
        }
        cBirth.close();

        return events;
    }

    public List<Event> getAllBirthdays() {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_EVENTS, null,
                COL_DELETED + "=0 AND " + COL_TYPE + "='birthday'",
                null, null, null, null);
        if (c.moveToFirst()) {
            do {
                list.add(cursorToEvent(c));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // Получить удалённые события за последние 90 дней
    public List<Event> getDeletedEventsWithin90Days() {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        long cutoff = System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000;
        Cursor c = db.query(TABLE_EVENTS, null,
                COL_DELETED + "=1 AND " + COL_DELETED_AT + ">?",
                new String[]{String.valueOf(cutoff)}, null, null, null);
        if (c.moveToFirst()) {
            do {
                events.add(cursorToEvent(c));
            } while (c.moveToNext());
        }
        c.close();
        return events;
    }

    // Восстановить событие (снять удаление)
    public void restoreEvent(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DELETED, 0);
        values.put(COL_DELETED_AT, 0);
        db.update(TABLE_EVENTS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Пометить как удалённое
    public void softDeleteEvent(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DELETED, 1);
        values.put(COL_DELETED_AT, System.currentTimeMillis());
        db.update(TABLE_EVENTS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private Event cursorToEvent(Cursor c) {
        Event e = new Event();
        e.setId(c.getLong(c.getColumnIndex(COL_ID)));
        e.setDate(c.getString(c.getColumnIndex(COL_DATE)));
        e.setType(c.getString(c.getColumnIndex(COL_TYPE)));
        e.setContent(c.getString(c.getColumnIndex(COL_CONTENT)));
        e.setDeleted(c.getInt(c.getColumnIndex(COL_DELETED)) == 1);
        e.setDeletedAt(c.getLong(c.getColumnIndex(COL_DELETED_AT)));
        return e;
    }
}